package au.edu.harbourhomes;

import android.os.Bundle;
import android.os.Parcel;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * AES-GCM protects Intent extras and saved rotation state. The key lives ONLY in memory.
 * A process restart or deletion makes old payloads unreadable. No customer file is created.
 */
public final class SessionCipher {
    public static final String EXTRA_DATA = "au.edu.harbourhomes.SEALED_CUSTOMER";
    private static SecretKey key = newKey();
    private static final byte[] AAD = "HarbourHomes/session/v1".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    private SessionCipher() {}

    private static SecretKey newKey() {
        try {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(256);
            return generator.generateKey();
        } catch (GeneralSecurityException e) { throw new IllegalStateException("Encryption unavailable", e); }
    }

    public static synchronized void clear() { key = newKey(); }

    public static synchronized byte[] seal(CustomerData data) {
        Bundle bundle = new Bundle();
        for (String field : CustomerData.KEYS) bundle.putString(field, data.get(field));
        bundle.putBoolean("consent", data.consent);
        bundle.putBoolean("research", data.research);
        bundle.putBoolean("partners", data.partners);
        bundle.putBoolean("marketing", data.marketing);
        Parcel parcel = Parcel.obtain();
        byte[] plain = null;
        try {
            parcel.writeBundle(bundle);
            plain = parcel.marshall();
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            cipher.updateAAD(AAD);
            byte[] encrypted = cipher.doFinal(plain);
            byte[] packet = Arrays.copyOf(iv, iv.length + encrypted.length);
            System.arraycopy(encrypted, 0, packet, iv.length, encrypted.length);
            return packet;
        } catch (GeneralSecurityException e) { throw new IllegalStateException("Could not protect session", e); }
        finally {
            if (plain != null) Arrays.fill(plain, (byte) 0);
            parcel.recycle();
        }
    }

    public static synchronized CustomerData open(byte[] packet) {
        if (packet == null || packet.length < 28 || packet.length > 20000) return null;
        Parcel parcel = Parcel.obtain();
        byte[] plain = null;
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, Arrays.copyOf(packet, 12)));
            cipher.updateAAD(AAD);
            plain = cipher.doFinal(packet, 12, packet.length - 12);
            parcel.unmarshall(plain, 0, plain.length);
            parcel.setDataPosition(0);
            Bundle bundle = parcel.readBundle(SessionCipher.class.getClassLoader());
            if (bundle == null) return null;
            CustomerData data = new CustomerData();
            for (String field : CustomerData.KEYS) {
                String value = bundle.getString(field, "");
                if (value.length() > 500) return null;
                data.set(field, value);
            }
            data.consent = bundle.getBoolean("consent");
            data.research = bundle.getBoolean("research");
            data.partners = bundle.getBoolean("partners");
            data.marketing = bundle.getBoolean("marketing");
            return data;
        } catch (GeneralSecurityException | RuntimeException e) {
            return null; // Corrupt, tampered or expired payload. Never log customer data.
        } finally {
            if (plain != null) Arrays.fill(plain, (byte) 0);
            parcel.recycle();
        }
    }
}
