package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.data.recoveryshared.DirectoryFixture
import cz.banger.fit.data.recoveryshared.InitialChoice
import cz.banger.fit.data.recoveryshared.InitialRequest
import cz.banger.fit.data.recoveryshared.InitialStatus
import cz.banger.fit.data.recoveryshared.initialOffer
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InitialReservationTest {
    private val choice = InitialChoice.CREATE_ACKNOWLEDGING_UNKNOWN

    private fun stage(root: Path) {
        Files.createDirectory(root)
        Files.createFile(root.resolve("journal.lock"))
        val fixture = DirectoryFixture(root)
        check(InitialRequest(fixture.inspect()).submit(fixture, choice) == InitialStatus.STAGED)
    }

    private fun verify(root: Path) {
        val profile = root.resolve("synthetic-one")
        repeat(2) {
            val fixture = DirectoryFixture(root)
            val state = fixture.inspect()
            check(state.pendingArtifacts && initialOffer(state) == InitialStatus.HOLD)
            check(InitialRequest(state).submit(fixture, choice) == InitialStatus.HOLD)
            check(Files.newDirectoryStream(profile).use { it.none() })
            check(Files.newDirectoryStream(root).use { it.count() } == 2)
        }
    }

    @Test
    fun reservationSurvivesRestart() {
        val args = InstrumentationRegistry.getArguments()
        val phase = args.getString("reservationPhase")
        val nonce = if (phase == null) UUID.randomUUID().toString() else
            requireNotNull(args.getString("reservationNonce"))
        require(UUID.fromString(nonce).toString() == nonce)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = context.noBackupFilesDir.toPath().toRealPath().resolve("bf-reserve-$nonce")
        when (phase) {
            "stage" -> stage(root)
            "resume" -> verify(root)
            null -> {
                stage(root)
                verify(root)
                val prior = root.resolve("synthetic-one/prior")
                Files.write(prior, byteArrayOf(42))
                val fixture = DirectoryFixture(root)
                check(InitialRequest(fixture.inspect()).submit(fixture, choice) == InitialStatus.HOLD)
                check(Files.readAllBytes(prior).contentEquals(byteArrayOf(42)))
                Files.delete(prior)
            }
            else -> error("Unknown reservation phase")
        }
        if (phase != "stage") {
            Files.delete(root.resolve("synthetic-one"))
            Files.delete(root.resolve("journal.lock"))
            Files.delete(root)
        }
    }
}
