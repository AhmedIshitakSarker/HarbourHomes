package au.edu.harbourhomes;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class SessionCipherTest {
    @Test public void roundTripPreservesProfileAndConsent() {
        CustomerData d = new CustomerData();
        d.set("name", "Alex Demo"); d.set("notes", "A quiet place"); d.consent = true; d.research = true;
        CustomerData restored = SessionCipher.open(SessionCipher.seal(d));
        assertNotNull(restored); assertEquals("Alex Demo", restored.get("name"));
        assertEquals("A quiet place", restored.get("notes")); assertTrue(restored.consent); assertTrue(restored.research);
    }
    @Test public void newNonceMakesEveryTransferDifferent() {
        CustomerData d = new CustomerData();
        assertFalse(java.util.Arrays.equals(SessionCipher.seal(d), SessionCipher.seal(d)));
    }
    @Test public void tamperedPayloadIsRejected() {
        byte[] packet = SessionCipher.seal(new CustomerData());
        packet[packet.length - 1] ^= 1;
        assertNull(SessionCipher.open(packet));
    }
    @Test public void deletionInvalidatesOldIntentAndRotationPayloads() {
        byte[] packet = SessionCipher.seal(new CustomerData());
        SessionCipher.clear();
        assertNull(SessionCipher.open(packet));
        assertNull(SessionCipher.open(new byte[5]));
    }
}
