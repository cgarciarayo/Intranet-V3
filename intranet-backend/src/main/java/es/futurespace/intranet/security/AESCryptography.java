package es.futurespace.intranet.security;

import lombok.extern.log4j.Log4j2;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

@Log4j2
public class AESCryptography {
    /*private static final String PASSPHRASE = System.getenv("PASSPHRASE") != null ? System.getenv("PASSPHRASE") : "intranetV32024";*/
    private static final String PASSPHRASE = "intranetV32024";
    private static final String CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int ITERATION_COUNT = 1000;
    private static final int KEY_SIZE = 128;

    private AESCryptography() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String decrypt(String encryptedText, String saltBase64, String ivBase64) throws Exception {
        if (encryptedText == null || saltBase64 == null || ivBase64 == null) {
            throw new IllegalArgumentException("El texto cifrado, la salt y el IV no deben ser nulos");
        }

        byte[] salt = Base64.getDecoder().decode(saltBase64);
        byte[] iv = Base64.getDecoder().decode(ivBase64);
        SecretKeySpec secretKey = generateKey(salt);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
        byte[] decodedText = Base64.getDecoder().decode(encryptedText);
        return new String(cipher.doFinal(decodedText));
    }

    private static SecretKeySpec generateKey(byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        char[] passChars = PASSPHRASE.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(passChars, salt, ITERATION_COUNT, KEY_SIZE);
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(KEY_ALGORITHM);
        byte[] keyBytes = keyFactory.generateSecret(spec).getEncoded();

        return new SecretKeySpec(keyBytes, "AES");
    }
}