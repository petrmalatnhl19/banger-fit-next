import cz.banger.fit.data.JournalExclusiveLockCandidate
import cz.banger.fit.data.JournalBusyException
import java.nio.file.*
import java.util.concurrent.*

// Disposable private root only. The directory itself is the unfinished reservation.
private class DirectoryFixture(private val root: Path, lineage: String = "synthetic-one",
                               private val afterCreate: () -> Unit = {}) : InitialBackend {
    init {
        require(root == root.toRealPath() && Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS))
        require(lineage.matches(Regex("synthetic-[a-z0-9]{1,32}")))
    }
    private val lock = JournalExclusiveLockCandidate(root.resolve("journal.lock").toFile())
    private val owner = ThreadLocal<Boolean>()
    private val evidence = InitialEvidence(
        InitialIdentity(lineage, "attempt", "db", KeyBinding(1, "key", KeyPurpose.DATABASE)),
        Snapshot(Storage.EMPTY, Keys.ABSENT, Phase.NONE, Phase.NONE, Identity.MATCH, Policy.BLOCKED),
        JournalRead.Absent, AnchorObservation.Absent, PriorHistory.UNKNOWN, true, false
    )

    override fun <T> exclusive(block: () -> T): T = lock.existingOnly {
        owner.set(true)
        try { block() } finally { owner.remove() }
    }

    fun inspect() = exclusive { observe() }

    override fun observe(): InitialEvidence {
        check(owner.get() == true)
        val pending = Files.newDirectoryStream(root).use { entries ->
            entries.any { it.fileName.toString() != "journal.lock" }
        }
        return evidence.copy(pendingArtifacts = pending)
    }

    override fun stageNewOnly(target: InitialIdentity) {
        check(target == evidence.target && observe() == evidence)
        Files.createDirectory(root.resolve(target.lineage))
        afterCreate()
    }

    override fun independentlyCurrent(): InitialIdentity? = null
    override fun reopenReadOnly(target: InitialIdentity) = false
}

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
