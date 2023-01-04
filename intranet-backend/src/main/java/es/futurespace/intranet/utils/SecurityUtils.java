package es.futurespace.intranet.utils;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.security.CurrentUser;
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
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;
import java.security.GeneralSecurityException;
import java.security.Security;
import java.util.*;

/**
 * Utility class for Spring Security.
 */
public final class SecurityUtils {

    static final long EXPIRATIONTIME = 60;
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
     * Get the current first error.
     *
     * @return the current user
     */
    public static String getCurrentFirtError() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();
        String error = "0";
        if (authentication != null) {
            error = ((CurrentUser) authentication.getPrincipal()).getError();
        }
        return error;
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
        if (authentication != null) {
            if (authentication.getPrincipal() instanceof UserDetails) {
                UserDetails springSecurityUser = (UserDetails) authentication.getPrincipal();
                return springSecurityUser.getAuthorities().contains(new SimpleGrantedAuthority(authority));
            }
        }
        return false;
    }

    /**
     * Checks if the token is expired
     *
     * @param authToken the token to be checked
     * @return <code>true</code> if the token is valid, <code>false</code> if not, <code>null</code> if token is not
     * given
     */
    public static boolean tokenExpired(String authToken) {
        Date expirationTime = Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(authToken.replace(TOKEN_PREFIX, ""))
                .getBody()
                .getExpiration();
        Date newDate = new Date();
        return !expirationTime.before(newDate);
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
     * Returns the login from the given token
     *
     * @param authToken the token to extract the login
     * @return the login from the given token, <code>null</code> if token is not given
     */
    public static String getUsernameFromToken(String authToken) {
        // if the token is null, return null
        if (null == authToken) return null;
        // decrypt the auth token
        String decrypted = decrypt(authToken);
        // split the token
        String[] parts = decrypted.split(":");
        // return the login
        return parts[0];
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
