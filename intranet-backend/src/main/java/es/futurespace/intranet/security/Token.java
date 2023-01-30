package es.futurespace.intranet.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * El token de seguridad
 */
@Getter
@AllArgsConstructor
public class Token {
    /**
     * La cadena de token como es
     */
    @JsonProperty("token")
    private String tokenString;
    /**
     * El nombre de usuario al que pertenece el token
     */
    @JsonProperty("username")
    private String username;
    /**
     * La fecha (en milis) en que expira el token
     */
    @JsonProperty("expires")
    private long expires;
}
