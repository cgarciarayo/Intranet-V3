package es.futurespace.intranet.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.security.KeyStore;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "authentication.xauth")
public class AuthenticationConfig {

    /**
     * Eliminamos la propiedad:
     * private static AuthenticationConfig self;
     * y el método asociado a la misma getInstance() que se utilizaba en los ficheros SecurityUtils y SecurityConfig
     * para poder llamar a una instancia de la clase de manera más adecuada que la propiedad self. He añadido una clase
     * SpringContext que proporciona una manera conveniente de acceder a los beans de Spring desde cualquier parte de la aplicación
     * la cual puede utilizarse con otras clases si fuera necesario.
     * Implemento la notación @Getter y  @Setter para que sea Lombok el encargo de la creación de los getters y setters correspondientes.
     */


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
**/
    @Autowired
    public AuthenticationConfig() {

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

    }

}
