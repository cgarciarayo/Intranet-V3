package es.futurespace.intranet.utils;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.extern.log4j.Log4j2;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

@Log4j2
public class CryptographyUtils {
    private static final Dotenv dotenv = Dotenv.configure()
            .directory(System.getProperty("user.dir") + "/src/main/resources")
            .filename(".env")
            .load();
    private static final String PASSPHRASE = dotenv.get("PASSPHRASE");
    private static final String CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding";
    private static final String KEY_ALGORITHM = "PBKDF2WithHmacSHA1";
    private static final int ITERATION_COUNT = 1000;
    private static final int KEY_SIZE = 128;

    private CryptographyUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String decrypt(String encryptedText, String saltBase64) throws Exception {
        if (encryptedText == null || saltBase64 == null) {
            throw new IllegalArgumentException("El texto cifrado y la salt no deben ser nulos");
        }

        byte[] salt;
        try {
            salt = Base64.getDecoder().decode(saltBase64);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Formato de salt inválido");
        }

        SecretKeySpec secretKey = generateKey(salt);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decodedText = Base64.getDecoder().decode(encryptedText);
        return new String(cipher.doFinal(decodedText));
    }

    private static SecretKeySpec generateKey(byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        log.info("PASSPHRASE: {}", PASSPHRASE);
        char[] passChars = PASSPHRASE.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(passChars, salt, ITERATION_COUNT, KEY_SIZE);
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(KEY_ALGORITHM);
        byte[] keyBytes = keyFactory.generateSecret(spec).getEncoded();

        return new SecretKeySpec(keyBytes, "AES");
    }
}