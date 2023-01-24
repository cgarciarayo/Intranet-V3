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
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

/**
 * Esta clase implementa un algoritmo de encriptado/desencriptado AES con tamano de clave de cifrado variable,
 * clave de cifrado variable, vector de inicializacion variable y salt (bits aleatorios variables).
 * <p>
 * Este algortimo es analogo y totalmente compatible al algoritmo utilizado para cifrado y
 * descrifado en front junto con la biblioteca crypto-js (Fichero \mixins\CryptoUtilsAES.js)
 */
public class CryptographyUtils {

    // Constantes para el encriptado/desencriptado
    public static final String password = Constants.CRYPTOGRAPHY_PASSWORD; // Usada en Front
    public static final String salt = Constants.CRYPTOGRAPHY_SALT; // Usada en Front
    public static final String iv = Constants.CRYPTOGRAPHY_IV; // Usada en Front
    public static final int keySizeFront = 128; // Usada en Front
    public static final int iterationCountFront = 1000; // Usada en Front

    private final Cipher cipher;

    public CryptographyUtils() {
        try {
            cipher = Cipher.getInstance(Constants.CRYPTOGRAPHY_CIPHER);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            throw fail(e);
        }
    }

    /**
     * Metodo para el cifrado de la informacion
     *
     * @param salt           - salt a utilizar
     * @param iv             - vector de inicializacion
     * @param keyWord        - palabra clave de cifrado a utilizar
     * @param iterationCount - Numero de veces que se va a hashear la informacion
     * @param keySize        - tamano de la clave de cifrado
     * @param plaintext      - texto plano a cifrar
     * @return String - informacion cifrada
     */
    public String encrypt(String salt, String iv, String keyWord, int iterationCount, int keySize, String plaintext) {
        try {
            SecretKey key = generateKey(salt, keyWord, iterationCount, keySize);
            byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, iv, plaintext.getBytes(StandardCharsets.UTF_8));
            return base64(encrypted);
        } catch (Exception e) {
            throw fail(e);
        }
    }

    /**
     * Metodo para el descifrado de la informacion
     *
     * @param salt           - salt a utilizar
     * @param iv             - vector de inicializacion
     * @param keyWord        - palabra clave de cifrado a utilizar
     * @param iterationCount - Numero de veces que se va a hashear la informacion
     * @param keySize        - tamano de la clave de cifrado
     * @param ciphertext     - texto cifrado que se quiere descifrar
     * @returnString String - texto plano
     */
    public String decrypt(String salt, String iv, String keyWord, int iterationCount, int keySize, String ciphertext) {
        SecretKey key = generateKey(salt, keyWord, iterationCount, keySize);
        byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, iv, base64(ciphertext));
        return new String(decrypted, StandardCharsets.UTF_8);
    }


    /**
     * Metodo que genera la clave de cifrado/descifrado
     *
     * @param salt           - salt a utilizar
     * @param keyWord        - palabra clave de cifrado a utilizar
     * @param iterationCount - Numero de veces que se va a hashear la informacion
     * @param keySize        - tamano de la clave de cifrado
     * @return Clave secreta de cifrado
     */
    private SecretKey generateKey(String salt, String keyWord, int iterationCount, int keySize) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(
                    Constants.CRYPTOGRAPHY_GENERATE_KEY);
            KeySpec spec = new PBEKeySpec(keyWord.toCharArray(),
                    hex(salt), iterationCount, keySize);
            SecretKey key = new SecretKeySpec(factory.
                    generateSecret(spec).getEncoded(), Constants.CIFRADO_BYTES);
            return key;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw fail(e);
        }
    }

    private byte[] doFinal(int encryptMode, SecretKey key, String iv, byte[] bytes) {
        try {
            cipher.init(encryptMode, key, new IvParameterSpec(hex(iv)));
            return cipher.doFinal(bytes);
        } catch (InvalidKeyException
                | InvalidAlgorithmParameterException
                | IllegalBlockSizeException
                | BadPaddingException e) {
            throw fail(e);
        }
    }

    public static String random(int length) {
        byte[] salt = new byte[length];
        new SecureRandom().nextBytes(salt);
        return hex(salt);
    }

    public static String base64(byte[] bytes) {
        return new String(Base64.encodeBase64(bytes));
    }

    public static byte[] base64(String str) {
        return Base64.decodeBase64(str.getBytes());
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

    private IllegalStateException fail(Exception e) {
        return new IllegalStateException(e);
    }
}
