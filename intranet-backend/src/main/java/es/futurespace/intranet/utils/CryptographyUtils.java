package es.futurespace.intranet.utils;

import es.futurespace.intranet.utils.constants.Constants;
import org.apache.tomcat.util.codec.binary.Base64;
import org.bouncycastle.util.encoders.DecoderException;
import org.bouncycastle.util.encoders.Hex;
import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

public class CryptographyUtils {

    // Constantes para el encriptado/desencriptado
    private static final String PASSWORD = "intranetV32024";
    private static final String CIPHER_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int KEY_SIZE = 128;
    private static final int ITERATION_COUNT = 1000;
    private static final String CRYPTOGRAPHY_GENERATE_KEY = "PBKDF2WithHmacSHA1";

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

    public static String encrypt(String data, String salt, String iv) {
        try {
            SecretKey key = generateKey(salt);
            byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, iv, data.getBytes(StandardCharsets.UTF_8));
            return base64(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String decrypt(String data, String salt, String iv) {
        try {
            SecretKey key = generateKey(salt);
            byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, iv, base64(data));
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static SecretKey generateKey(String salt) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(CRYPTOGRAPHY_GENERATE_KEY);
            KeySpec spec = new PBEKeySpec(PASSWORD.toCharArray(), hex(salt), ITERATION_COUNT, KEY_SIZE);
            return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), Constants.CIFRADO_BYTES);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] doFinal(int encryptMode, SecretKey key, String iv, byte[] bytes) {
        try {
            cipher.init(encryptMode, key, new IvParameterSpec(hex(iv)));
            return cipher.doFinal(bytes);
        } catch (InvalidKeyException | InvalidAlgorithmParameterException | IllegalBlockSizeException | BadPaddingException e) {
            throw new IllegalStateException(e);
        }
    }

    public static String base64(byte[] bytes) {
        return new String(Base64.encodeBase64(bytes, false));
    }

    public static byte[] base64(String str) {
        return Base64.decodeBase64(str);
    }

    public static String hex(byte[] bytes) {
        return new String(Hex.encode(bytes));
    }

    public static byte[] hex(String str) {
        try {
            return Hex.decode(str.getBytes());
        } catch (DecoderException e) {
            throw new IllegalStateException(e);
        }
    }
}