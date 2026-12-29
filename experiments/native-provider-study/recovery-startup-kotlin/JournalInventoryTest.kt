package cz.banger.fit.data

import cz.banger.fit.data.JournalInventoryCandidate.Status
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyStore
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import javax.crypto.spec.SecretKeySpec

private fun snapshot(root: Path) = Files.newDirectoryStream(root).use { stream ->
    stream.associate { it.fileName.toString() to Files.readAllBytes(it).toList() }
}

fun main() {
    val tmp = Files.createTempDirectory("inventory-host-").toRealPath()
    try {
        val owner = Files.createDirectory(tmp.resolve("owner"))
        val data = Files.createDirectory(tmp.resolve("generation"))
        val lock = owner.resolve("journal.lock")
        val keys = KeyStore.getInstance("JCEKS").apply { load(null, null) }
        val probe = JournalInventoryCandidate(owner, data, keys)
        fun verify(expected: Status, target: JournalInventoryCandidate = probe) {
            val before = snapshot(owner) to snapshot(data)
            val aliases = keys.aliases().asSequence().toSet()
            repeat(2) {
                check(target.inspect().status == expected)
                check(before == (snapshot(owner) to snapshot(data)))
                check(aliases == keys.aliases().asSequence().toSet())
            }
        }
        verify(Status.UNAVAILABLE)
        Files.write(lock, byteArrayOf(9, 8))
        verify(Status.EMPTY_OBSERVED)
        verify(Status.EMPTY_OBSERVED, JournalInventoryCandidate(owner, owner, keys))
        verify(Status.UNAVAILABLE, JournalInventoryCandidate(owner, tmp.resolve("missing"), keys))
        check(Files.notExists(tmp.resolve("missing")))
        val unloaded = JournalInventoryCandidate(owner, data, KeyStore.getInstance("JCEKS"))
        verify(Status.UNAVAILABLE, unloaded)
        check(unloaded.inspect().reason == JournalInventoryCandidate.Reason.KEYSTORE)
        check(probe.inspect().reason == null)
        JournalExclusiveLockCandidate(lock.toFile()).exclusive {
            val busy = probe.inspect()
            check(busy.status == Status.UNAVAILABLE && busy.reason == JournalInventoryCandidate.Reason.BUSY)
        }
        val gate = JournalExclusiveLockCandidate(lock.toFile())
        val sentinel = IllegalStateException("synthetic cancellation")
        val failure = runCatching {
            gate.existingOnly {
                val second = CompletableFuture.supplyAsync { probe.inspect() }.get(5, TimeUnit.SECONDS)
                check(second.reason == JournalInventoryCandidate.Reason.BUSY)
                throw sentinel
            }
        }.exceptionOrNull()
        check(failure === sentinel)
        verify(Status.EMPTY_OBSERVED)
        println("PASS: cross-thread refusal and owner release after failure")
        for (name in listOf("journal.db-wal", "journal.db-shm", "journal.db-journal",
            "initialization.marker.new", "initialization.marker.bak", "journal.envelope.new",
            "journal.envelope.bak", "journal.db", "unrecognized")) {
            val entry = Files.write(data.resolve(name), byteArrayOf(1, 2))
            verify(Status.EVIDENCE)
            check(probe.inspect().generationEntries == setOf(name))
            Files.delete(entry)
        }
        for (name in listOf(".active-1.tmp", ".journal-1.tmp", "active-generation", "recovery.journal")) {
            val entry = Files.write(owner.resolve(name), byteArrayOf(3))
            verify(Status.EVIDENCE)
            check(probe.inspect().ownerEntries == setOf(name))
            Files.delete(entry)
        }
        val link = Files.createSymbolicLink(data.resolve("journal.db"), lock)
        verify(Status.UNAVAILABLE)
        Files.delete(link)
        keys.setKeyEntry("banger-fit-synthetic-test", SecretKeySpec(ByteArray(16), "AES"), charArrayOf('x'), null)
        verify(Status.EVIDENCE)
        check(probe.inspect().syntheticAliases == 1)
        Files.delete(lock)
        Files.createSymbolicLink(lock, Files.write(tmp.resolve("other"), byteArrayOf(7)))
        verify(Status.UNAVAILABLE)
        println("PASS: existing-only inventory, 13 artifacts, aliases, unavailable paths, contention and links")
    } finally {
        tmp.toFile().deleteRecursively()
    }
}
