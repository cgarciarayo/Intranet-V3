package es.futurespace.intranet.utils;

import es.futurespace.intranet.config.AuthenticationConfig;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.security.CurrentUser;
import es.futurespace.intranet.security.AuthenticatedUser;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import io.jsonwebtoken.Jwts;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.util.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.util.*;

/**
 * Utility class for Spring Security.
 */
public final class SecurityUtils {
    static final String SECRET = Constants.SECURITYUTILS_SECRET;
    static final String TOKEN_PREFIX = Constants.SECURITYUTILS_TOKEN_PREFIX;
    static final String HEADER_STRING = Constants.SECURITYUTILS_HEADER_STRING;

    /**
     * Instance of logger
     */
    private final static Logger log = LoggerFactory.getLogger(SecurityUtils.class);
    /**
     * Bytes of the key
     */
    private final static byte[] KEY_BYTES = new byte[]{0x00, 0x01, 0x02, 0x03,
            0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e,
            0x0f};
    /**
     * The instance of the secret key specification
     */
    private final static SecretKeySpec key = new SecretKeySpec(KEY_BYTES, Constants.CIFRADO_BYTES);

    /**
     * Contains:
     * 1 -> Key: ipClient - Value: ipClientAdress
     * 2 -> Key: userAgent - Value: userAgentName
     */
    static final Map<String, Object> clientCredentials = new HashMap<String, Object>();


    private SecurityUtils() {
    }

    /**
     * Crea un nuevo token utilizando los datos dados
     *
     * @param userDetails los datos del usuario
     * @param seed        la semilla
     * @return el token creado
     */
    public static Token createToken(UserDetails userDetails, String seed) {
        // get the expiration date (in milliseconds)
        long expires = System.currentTimeMillis() + 1000L * AuthenticationConfig.getInstance().getTokenValidity();
        // modify username to avoid domain
        String username = userDetails.getUsername();
        // generate the token string
        String token = username + ":" + expires + ":" + computeSignatureWithoutExpiration(userDetails, seed) + ":" + seed;
        // and create the token (encrypting it)
        return new Token(encrypt(token), username, expires);
    }

    /**
     * Guarda las credenciales del Cliente cuando se autentica correctamente
     *
     * @param req
     */
    public static void addClientCredentials(HttpServletRequest req) {
        // Se añade la dirección ip del cliente autenticado
        clientCredentials.put("ipClient", SecurityUtils.getClientIp(req));
        clientCredentials.put("userAgent", SecurityUtils.getUserAgent(req));
    }

    /**
     * Devuelve la huella digital del token dado
     *
     * @param authToken el token para extraer la huella digital
     * @return la huella digital del token dado, <code>null</code> si no se da el token
     */
    public static String getFingerprintFromToken(String authToken) {
        // if the token is null, return null
        if (null == authToken) {
            return null;
        }
        // decrypt the auth token
        String decrypted = decrypt(authToken);
        // split the token
        String[] parts = decrypted.split(":");
        // return the fingerprint
        return parts[2];
    }

    /**
     * Comprueba la validez del token ignorando la fecha de caducidad
     *
     * @param authToken   el token de autenticación que debe ser validado
     * @param userDetails los detalles del usuario
     * @return <code>true</code> si el token es valido, <code>false</code> si no lo es
     */
    public static Boolean validateTokenWithoutExpiration(String authToken, UserDetails userDetails) {
        // if the token is null, return null
        if (authToken == null) {
            return false;
        }
        // decrypt the auth token
        String decrypted = decrypt(authToken);
        // split the token in parts
        String[] parts = decrypted.split(":");
        // take the signature
        String signature = parts[2];
        // the seed
        String seed = parts[3];
        // and compute the signature without expiration
        String signatureToMatch = computeSignatureWithoutExpiration(userDetails, seed);
        // if the signature matches
        if (Objects.equals(signature, signatureToMatch)) {
            // if the user details is an instance of the custom implementation
            if (userDetails instanceof AuthenticatedUser) {
                // validate the fingerprint
                return Objects.equals(signature, ((AuthenticatedUser) userDetails).getFingerprint());
            }
            // otherwise return true, the token is valid anyway
            return true;
        }
        // otherwise, return false the signature doesn't match
        return false;
    }

    /**
     * Elimina al usuario del Contexto de Seguridad
     *
     * @param user            que el usuario se desconecte
     * @param sessionRegistry el registro de la sesión donde se eliminará el usuario
     */
    public static void removePrincipal(String user, SessionRegistry sessionRegistry) {
        // get the list of principals
        List<Object> principals = sessionRegistry.getAllPrincipals();
        // loop over them
        for (Object o : principals) {
            // cast each of them to an user representation
            User principal = (User) o;
            // if is the user to be disconnected
            if (principal.getUsername().equals(user)) {
                principal.eraseCredentials();
                // get all session for this user
                List<SessionInformation> sessionList = sessionRegistry.getAllSessions(principal, true);
                // loop over each one, to remove them
                for (SessionInformation info : sessionList) {
                    sessionRegistry.removeSessionInformation(info.getSessionId());
                    info.expireNow();
                }
            }
        }
    }

    /**
     * Extiende el tiempo de expiración del token dado
     *
     * @param authToken el token de autenticidad que se va a ampliar
     * @return el token ampliado
     */
    public static String extendToken(String authToken) {
        // if the token is null, return null
        if (authToken == null) {
            return null;
        }
        // decrypt the auth token
        String decrypted = decrypt(authToken);
        // split the token in parts
        String[] parts = decrypted.split(":");
        // get the expiration date (in milliseconds)
        long expires = System.currentTimeMillis() + 1000L * AuthenticationConfig.getInstance().getTokenValidity();
        // regenerate the token string with the new expired time
        String extendedToken = parts[0] + ":" + expires + ":" + parts[2] + ":" + parts[3];
        // and encrypt it before return it
        return encrypt(extendedToken);

    }

    /**
     * Comprueba si el token está expirado
     *
     * @param authToken el token que se va a comprobar
     * @return <code>true</code> si el token es válido, <code>false</code> si no lo es, <code>null</code> si no se da el token
     */
    public static boolean tokenExpired(String authToken) {
        // if the token is null, return true
        if (null == authToken){
            return true;
        }
        // decrypt the auth token
        String decrypted = decrypt(authToken);
        // split the token in parts
        String[] parts = decrypted.split(":");
        // get the timestamp
        long expires = Long.parseLong(parts[1]);
        // check if it's expired or not
        return expires < System.currentTimeMillis();
    }

    /**
     * Método que obtiene la dirección IP del cliente que envía la petición HTTP
     *
     * @param request
     * @return remoteAddr
     */
    public static String getClientIp(HttpServletRequest request) {
        String remoteAddr = "";
        if (request != null) {
            remoteAddr = request.getHeader("X-FORWARDED-FOR");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }
        return remoteAddr;
    }

    /**
     * Método que obtiene el User-Agent a partir de la HTTP request
     *
     * @param request
     * @return
     */
    public static String getUserAgent(HttpServletRequest request) {
        String userAgent = "";
        if (request != null) {
            userAgent = request.getHeader("User-Agent");
        }
        return userAgent;
    }

    /**
     * Comprueba si el token es válido o no, si ha expirado, o si la ip del cliente es distinta de la
     * dirección ip que le llega en el token de la petición HTTP.
     *
     * @param request
     * @return
     */
    public static Boolean validateToken(HttpServletRequest request) {
        final String ipAddress = SecurityUtils.getClientIp(request);
        final String userAgent = SecurityUtils.getUserAgent(request);
        // Cuando la dir.Ip del cliente authenticado es distinta de la del cliente que hace la peticion con el token
        // Si se quieren hacer pruebas en POSTMAN se descomentan las siguientes 2 lineas
        return ipAddress.equals(clientCredentials.get("ipClient")) && userAgent.equals(clientCredentials.get("userAgent"));
    }

    /**
     * Get the current user.
     *
     * @return the current user
     */
    public static EmEmpleados getCurrentUser() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        EmEmpleados currentUser = null;
        if (authentication != null) {
            currentUser = ((CurrentUser) authentication.getPrincipal()).getEmpleado();
        }
        return currentUser;
    }

    /**
     * Get the login of the current user.
     *
     * @return the login of the current user
     */
    public static String getCurrentUserLogin() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        String userName = null;
        if (authentication != null) {
            if (authentication.getPrincipal() instanceof UserDetails) {
                UserDetails springSecurityUser = (UserDetails) authentication.getPrincipal();
                userName = springSecurityUser.getUsername();
            } else if (authentication.getPrincipal() instanceof String) {
                userName = (String) authentication.getPrincipal();
            }
        }
        return userName;
    }

    public static Integer getCurrentUserUidCia() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        Integer uidCia = null;
        if (authentication != null) {
            if (authentication.getPrincipal() instanceof CurrentUser) {
                CurrentUser springSecurityUser = (CurrentUser) authentication.getPrincipal();
                uidCia = springSecurityUser.getUidEmpleadoCIA();
            } else if (authentication.getPrincipal() instanceof Integer) {
                uidCia = (Integer) authentication.getPrincipal();
            }
        }
        return uidCia;
    }


    /**
     * Check if a user is authenticated.
     *
     * @return true if the user is authenticated, false otherwise
     */
    public static boolean isAuthenticated() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Collection<? extends GrantedAuthority> authorities = securityContext.getAuthentication().getAuthorities();
        if (authorities != null) {
            for (GrantedAuthority authority : authorities) {
                if (authority.getAuthority().equals(AuthoritiesConstants.ANONYMOUS)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * If the current user has a specific authority (security role).
     *
     * <p>The name of this method comes from the isUserInRole() method in the Servlet API</p>
     *
     * @param authority the authorithy to check
     * @return true if the current user has the authority, false otherwise
     */
    public static boolean isCurrentUserInRole(String authority) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails springSecurityUser = (UserDetails) authentication.getPrincipal();
            return springSecurityUser.getAuthorities().contains(new SimpleGrantedAuthority(authority));
        }

        return false;
    }

    /**
     * Decrypts the given string
     *
     * @param str the string to be decrypted
     * @return the decrypted string, or an empty string if the decryption cannot be executed
     */
    public static String decrypt(String str) {
        try {
            // initialize the cipher
            Cipher cipher = getCipher();
            // initialize the cypher
            cipher.init(Cipher.DECRYPT_MODE, key);
            // execute the decryption and decode it from base64
            return new String(cipher.doFinal(SecurityUtils.decodeBase64(str)));
        } catch (GeneralSecurityException e) {
            log.error(e.getMessage());
            return "";
        }
    }

    /**
     * Encodes the given byte array into a base64 string
     *
     * @param bytes the bytes to be encoded
     * @return the base64 encoded string
     */
    private static String encodeBase64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    /**
     * Decodes the given base64 string into a byte array
     *
     * @param str the base64 string to be decoded
     * @return the decoded byte array
     */
    private static byte[] decodeBase64(String str) {
        return Base64.getDecoder().decode(str);
    }

    /**
     * Returns the instance of the cipher
     *
     * @return the instance of the cipher
     */
    private static Cipher getCipher() throws GeneralSecurityException {
        // add the bouncy castle provider
        Security.addProvider(new BouncyCastleProvider());
        // initialize the cipher
        return Cipher.getInstance("AES/ECB/PKCS7Padding", "BC");
    }

    /**
     * Devuelve el nombre de usuario del token dado
     *
     * @param authToken el token para extraer el nombre de usuario
     * @return el nombre de usuario del token dado, <code>null</code> si no se da el token
     */
    public static String getUsernameFromToken(String authToken) {
        // if the token is null, return null
        if (null == authToken) {
            return null;
        }
        // decrypt the auth token
        String decrypted = decrypt(authToken);
        // split the token
        String[] parts = decrypted.split(":");
        // return the login
        return StringUtils.hasText(parts[0]) ? parts[0] : "sin-autenticar";
    }

    /**
     * Ejecuta el cálculo de la firma basándose en los datos del usuario y la semilla dada
     *
     * @param userDetails los detalles del usuario
     * @param seed        la semilla para calcular la firma
     * @return la firma calculada
     * @throws IllegalStateException si el algoritmo de encriptación no está disponible
     */
    private static String computeSignatureWithoutExpiration(UserDetails userDetails, String seed) {
        // create the digester
        MessageDigest digest;
        try {
            // initialize it
            digest = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            log.error(LogConstants.LOG_INFO_EXCEPCION, userDetails.getUsername(), e);
            throw new IllegalStateException("No MD5 algorithm available!");
        }
        // create the signature string
        String signature = userDetails.getUsername() + ":" +
                userDetails.getPassword() + ":" +
                AuthenticationConfig.getInstance().getSecretKey() +
                seed;
        // encode it and return its bytes
        return new String(Hex.encode(digest.digest(signature.getBytes())));
    }

    /**
     * Encrypts the given string
     *
     * @param str the string to be encrypted
     * @return the encrypted string, or an empty string if the encryption cannot be executed
     */
    public static String encrypt(String str) {
        try {
            // initialize the cipher
            Cipher cipher = getCipher();
            // initialize the cypher
            cipher.init(Cipher.ENCRYPT_MODE, key);
            // execute the encryption and encode it to base64
            return SecurityUtils.encodeBase64(cipher.doFinal(str.getBytes()));
        } catch (GeneralSecurityException e) {
            log.error(LogConstants.LOG_ERROR_ENCRIPTADO_STRING, e);
            return "";
        }
    }
}
