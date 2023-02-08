package es.futurespace.intranet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "authentication.xauth")
public class AuthenticationConfig {

    /**
     * Instancia estática para permitir el acceso estático a las propiedades
     * configuradas
     */
    private static AuthenticationConfig self;

    /**
     * La clave secreta que se utilizará para el cálculo de las fichas
     */
    private String secretKey;
    /**
     * La validez (en segundos) de las tokens
     */
    private int tokenValidity;
    /**
     * La lista de las rutas que deben ser ignoradas
     */
    private String[] ignoredPaths;

    /**
     * Crea una nueva instancia vacía
     */
    public AuthenticationConfig() {
        self = this;
    }

    /**
     * Crea una nueva instancia con los datos dados
     *
     * @param secretKey     la clave secreta
     * @param tokenValidity la validez del token
     * @param ignoredPaths  la lista de rutas ignoradas
     */
    public AuthenticationConfig(String secretKey, int tokenValidity, String[] ignoredPaths) {
        this.secretKey = secretKey;
        this.tokenValidity = tokenValidity;
        this.ignoredPaths = ignoredPaths;
        self = this;
    }

    /**
     * Devuelve la instancia estática de esta clase
     *
     * @return la instancia estática de esta clase
     */
    public static AuthenticationConfig getInstance() {
        return self;
    }

    /**
     * Obtiene la clave secreta.
     *
     * @return la clave secreta
     */
    public String getSecretKey() {
        return secretKey;
    }

    /**
     * Establece la clave secreta.
     *
     * @param secretKey la clave secreta
     */
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * Obtiene la validez del token.
     *
     * @return la validez del token
     */
    public int getTokenValidity() {
        return tokenValidity;
    }

    /**
     * Establece la validez del token.
     *
     * @param tokenValidity la validez del token
     */
    public void setTokenValidity(int tokenValidity) {
        this.tokenValidity = tokenValidity;
    }

    /**
     * Obtener la cadena de rutas ignoradas.
     *
     * @return la cadena de rutas ignoradas
     */
    public String[] getIgnoredPaths() {
        return ignoredPaths;
    }

    /**
     * Establece la cadena de rutas ignoradas.
     *
     * @param ignoredPaths la cadena de rutas ignoradas
     */
    public void setIgnoredPaths(String[] ignoredPaths) {
        this.ignoredPaths = ignoredPaths;
    }

}