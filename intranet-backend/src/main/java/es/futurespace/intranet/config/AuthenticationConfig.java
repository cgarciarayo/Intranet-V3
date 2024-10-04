package es.futurespace.intranet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "authentication.xauth")
public class AuthenticationConfig {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationConfig.class);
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
     * El tiempo de espera de la sesión en milisegundos
     */
    private long sessionTimeout;

    /**
     * Crea una nueva instancia vacía
     **/
    @Autowired
    public AuthenticationConfig() {}

    /**
     * Crea una nueva instancia con los datos dados
     *
     * @param secretKey     la clave secreta
     * @param tokenValidity la validez del token
     * @param ignoredPaths  la lista de rutas ignoradas
     */
    public AuthenticationConfig(final String secretKey, final int tokenValidity, final String... ignoredPaths) {
        this.secretKey = secretKey;
        this.tokenValidity = tokenValidity;
        this.ignoredPaths = ignoredPaths;
    }

    @PostConstruct
    public void init() {
        log.info("Token Validity: {} seconds", tokenValidity);
        log.info("Session Timeout: {} milliseconds", sessionTimeout);
    }
}

