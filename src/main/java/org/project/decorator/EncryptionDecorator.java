package org.project.decorator;

import org.project.model.Document;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

/**
 * Decorator that encrypts the document content with AES-256-GCM.
 * The key is derived from a password (PBKDF2), so the file can be decrypted later.
 * Output layout: [salt 16 bytes][iv 12 bytes][ciphertext + auth tag]
 */
public class EncryptionDecorator extends DocumentDecorator {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int SALT_SIZE = 16;
    private static final int IV_SIZE = 12;
    private static final int TAG_BITS = 128;
    private static final int ITERATIONS = 120_000;

    private final char[] password;

    public EncryptionDecorator(Document document, char[] password) {
        super(document);
        this.password = password.clone();
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = factory.generateSecret(new PBEKeySpec(password, salt, ITERATIONS, 256)).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    @Override
    public byte[] getContent() throws IOException {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_SIZE];
            byte[] iv = new byte[IV_SIZE];
            random.nextBytes(salt);
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(document.getContent());

            return ByteBuffer.allocate(SALT_SIZE + IV_SIZE + encrypted.length)
                    .put(salt).put(iv).put(encrypted).array();
        } catch (GeneralSecurityException e) {
            throw new IOException("Encryption failed", e);
        }
    }

    /** Throws GeneralSecurityException if the password is wrong or the data was modified. */
    public static byte[] decrypt(byte[] data, char[] password) throws GeneralSecurityException {
        if (data.length < SALT_SIZE + IV_SIZE) {
            throw new GeneralSecurityException("Data is too short to be encrypted content");
        }
        ByteBuffer buffer = ByteBuffer.wrap(data);
        byte[] salt = new byte[SALT_SIZE];
        byte[] iv = new byte[IV_SIZE];
        buffer.get(salt);
        buffer.get(iv);
        byte[] encrypted = new byte[buffer.remaining()];
        buffer.get(encrypted);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), new GCMParameterSpec(TAG_BITS, iv));
        return cipher.doFinal(encrypted);
    }

    @Override
    public void displayInfo() {
        document.displayInfo();
        System.out.println("Feature: Encrypted (AES-256-GCM)");
    }
}
