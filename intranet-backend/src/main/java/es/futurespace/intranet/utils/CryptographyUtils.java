package es.futurespace.intranet.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Base64;
import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.HashMap;
import java.util.Map;

public class CryptographyUtils {
    private static final String PASSPHRASE = System.getenv("PASSPHRASE");
    private static final int KEY_SIZE = 128;
    private static final int ITERATION_COUNT = 1000;
    private static final int SALT_LENGTH = 16; // 128 bits / 8 bits per byte
    private static final int IV_LENGTH = 16; // 128 bits / 8 bits per byte
    private static final String CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String CRYPTOGRAPHY_GENERATE_KEY = "PBKDF2WithHmacSHA256";
    private static final Cipher cipher;

    private CryptographyUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    static {
        try {
            cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Map<String, String> encrypt(String data) {
        try {
            byte[] salt = generateRandomBytes(SALT_LENGTH);
            byte[] iv = generateRandomBytes(IV_LENGTH);
            SecretKey key = generateKey(salt);

            JsonObject dataToEncrypt = new JsonObject();
            dataToEncrypt.addProperty("account", data);
            dataToEncrypt.addProperty("salt", Base64.getEncoder().encodeToString(salt));
            dataToEncrypt.addProperty("iv", Base64.getEncoder().encodeToString(iv));

            String jsonData = dataToEncrypt.toString();
            byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, iv, jsonData.getBytes(StandardCharsets.UTF_8));

            Map<String, String> result = new HashMap<>();
            result.put("encryptedAccount", Base64.getEncoder().encodeToString(encrypted));
            result.put("salt", Base64.getEncoder().encodeToString(salt));
            result.put("iv", Base64.getEncoder().encodeToString(iv));
            return result;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String decrypt(String encryptedData, String base64Salt, String base64Iv) {
        try {
            byte[] salt = Base64.getDecoder().decode(base64Salt);
            byte[] iv = Base64.getDecoder().decode(base64Iv);
            SecretKey key = generateKey(salt);
            byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, iv, Base64.getDecoder().decode(encryptedData));
            String decryptedText = new String(decrypted, StandardCharsets.UTF_8);

            JsonObject decryptedData = JsonParser.parseString(decryptedText).getAsJsonObject();
            return decryptedData.get("account").getAsString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static SecretKey generateKey(byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(CRYPTOGRAPHY_GENERATE_KEY);
        KeySpec spec = new PBEKeySpec(PASSPHRASE.toCharArray(), salt, ITERATION_COUNT, KEY_SIZE);
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
    }

    private static byte[] doFinal(int encryptMode, SecretKey key, byte[] iv, byte[] bytes) throws IllegalBlockSizeException, BadPaddingException, InvalidAlgorithmParameterException, InvalidKeyException {
        cipher.init(encryptMode, key, new IvParameterSpec(iv));
        return cipher.doFinal(bytes);
    }

    private static byte[] generateRandomBytes(int length) {
        byte[] bytes = new byte[length];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }
}