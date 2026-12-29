import cz.banger.fit.data.JournalExclusiveLockCandidate
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path

// Disposable private root only. The directory itself is the unfinished reservation.
internal class DirectoryFixture(private val root: Path, lineage: String = "synthetic-one",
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
