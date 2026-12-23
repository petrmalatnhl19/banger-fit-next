package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import java.security.KeyStore
import java.util.UUID
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalAuthenticationKeyCandidateTest {
    @Test
    fun dedicatedKeyAuthenticatesAndRejectsTampering() {
        val alias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val otherAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val provider = JournalAuthenticationKeyCandidate(alias, store)
            assertNull(provider.existing())
            val key = provider.createFresh()
            assertNull(key.encoded)
            val payload = byteArrayOf(1, 2, 3)
            val auth = JournalAuthenticationCandidate(key)
            val tag = auth.tag(payload)
            assertTrue(JournalAuthenticationCandidate(checkNotNull(provider.existing())).verify(payload, tag))
            assertFalse(auth.verify(byteArrayOf(1, 2, 4), tag))
            assertFalse(auth.verify(payload, tag.copyOf(31)))
            val other = JournalAuthenticationKeyCandidate(otherAlias, store).createFresh()
            assertFalse(JournalAuthenticationCandidate(other).verify(payload, tag))
            try {
                provider.createFresh()
                fail("Existing key must not be replaced")
            } catch (_: IllegalStateException) {
                // Expected rejection.
            }
            assertTrue(JournalAuthenticationCandidate(checkNotNull(provider.existing())).verify(payload, tag))
            store.deleteEntry(alias)
            assertNull(provider.existing())
        } finally {
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            if (store.containsAlias(otherAlias)) store.deleteEntry(otherAlias)
        }
    }
}
