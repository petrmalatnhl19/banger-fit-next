import cz.banger.fit.data.JournalBusyException
import java.nio.file.*
import java.util.concurrent.*

private fun isolatedDirectory(test: (Path) -> Unit) {
    val root = Files.createTempDirectory("bf-reserve-").toRealPath()
    try {
        Files.createFile(root.resolve("journal.lock"))
        test(root)
    } finally {
        Files.walk(root).use { paths ->
            paths.sorted(Comparator.reverseOrder()).forEach { Files.delete(it) }
        }
    }
}

private val acknowledgeHistory = InitialChoice.CREATE_ACKNOWLEDGING_UNKNOWN

fun main(args: Array<String>) {
    if (args.isNotEmpty()) {
        val root = Paths.get(args.single())
        require(root.fileName.toString().startsWith("bf-reserve-"))
        val child = DirectoryFixture(root) { Runtime.getRuntime().halt(73) }
        InitialRequest(child.inspect()).submit(child, acknowledgeHistory)
        error("Crash point missed")
    }

    for (kind in listOf("directory", "file", "link", "orphan")) isolatedDirectory { root ->
        val backend = DirectoryFixture(root)
        val request = InitialRequest(backend.inspect())
        val path = root.resolve(if (kind == "orphan") "unknown" else "synthetic-one")
        when (kind) {
            "directory" -> Files.write(Files.createDirectory(path).resolve("prior"), byteArrayOf(42))
            "link" -> Files.createSymbolicLink(path, Paths.get("missing"))
            else -> Files.write(path, byteArrayOf(42))
        }
        check(request.submit(backend, acknowledgeHistory) == InitialStatus.HOLD)
        check(initialOffer(backend.inspect()) == InitialStatus.HOLD)
        if (kind == "link") check(Files.readSymbolicLink(path) == Paths.get("missing"))
        else check(Files.readAllBytes(if (kind == "directory") path.resolve("prior") else path)
            .contentEquals(byteArrayOf(42)))
        check(Files.newDirectoryStream(root).use { it.count() } == 2)
    }

    isolatedDirectory { root ->
        check(runCatching { DirectoryFixture(root, "synthetic-../escape") }.isFailure)
        val backend = DirectoryFixture(root)
        val state = backend.inspect()
        check(runCatching { backend.stageNewOnly(state.target) }.isFailure)
        check(InitialRequest(state).submit(backend, InitialChoice.CREATE) == InitialStatus.HOLD)
        val pool = Executors.newFixedThreadPool(2)
        val barrier = CyclicBarrier(2)
        try {
            val attempts = List(2) {
                val peer = DirectoryFixture(root)
                val request = InitialRequest(peer.inspect())
                pool.submit<InitialStatus> {
                    barrier.await(3, TimeUnit.SECONDS)
                    try { request.submit(peer, acknowledgeHistory) }
                    catch (_: JournalBusyException) { InitialStatus.HOLD }
                }
            }
            val results = attempts.map { it.get(4, TimeUnit.SECONDS) }
            check(results.toSet() == setOf(InitialStatus.STAGED, InitialStatus.HOLD))
            check(initialOffer(backend.inspect()) == InitialStatus.HOLD)
        } finally { pool.shutdownNow() }
    }

    isolatedDirectory { root ->
        val process = ProcessBuilder(System.getProperty("java.home") + "/bin/java",
            "-cp", System.getProperty("java.class.path"), "InitialDirectoryTestKt", root.toString())
            .inheritIO().start()
        try {
            check(process.waitFor(5, TimeUnit.SECONDS) && process.exitValue() == 73)
        } finally { if (process.isAlive) process.destroyForcibly().waitFor() }
        repeat(2) {
            val fresh = DirectoryFixture(root)
            val state = fresh.inspect()
            check(state.pendingArtifacts && initialOffer(state) == InitialStatus.HOLD)
            check(InitialRequest(state).submit(fresh, acknowledgeHistory) == InitialStatus.HOLD)
            check(Files.newDirectoryStream(root.resolve("synthetic-one")).use { it.none() })
        }
    }
    println("PASS: initial directory collisions, contention and process death before key creation")
}
