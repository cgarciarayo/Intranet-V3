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

    // Constantes para el encriptado/desencriptado
    private static final String PASSPHRASE = "intranetV32024";
    private static final int KEY_SIZE = 128;
    private static final int ITERATION_COUNT = 1000;
    private static final int SALT_LENGTH = 16; // 128 bits / 8 bits per byte
    private static final int IV_LENGTH = 16; // 128 bits / 8 bits per byte
    private static final String CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String CRYPTOGRAPHY_GENERATE_KEY = "PBKDF2WithHmacSHA256";
    private static final Cipher cipher;

    // Constructor privado para ocultar el constructor público implícito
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
            // Genera salt y IV aleatorios
            byte[] salt = generateRandomBytes(SALT_LENGTH);
            byte[] iv = generateRandomBytes(IV_LENGTH);

            // Genera la clave
            SecretKey key = generateKey(salt);

            // Cifra los datos
            byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, iv, data.getBytes(StandardCharsets.UTF_8));

            // Retorna el resultado cifrado con salt e IV en formato Base64
            Map<String, String> result = new HashMap<>();
            result.put("encryptedAccount", base64Encode(encrypted));
            result.put("salt", base64Encode(salt));
            result.put("iv", base64Encode(iv));
            return result;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String decrypt(String encryptedData, String base64Salt, String base64Iv) {
        try {
            byte[] salt = base64Decode(base64Salt);
            byte[] iv = base64Decode(base64Iv);
            SecretKey key = generateKey(salt);
            byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, iv, base64Decode(encryptedData));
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

    private static String base64Encode(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static byte[] base64Decode(String str) {
        return Base64.getDecoder().decode(str);
    }
}