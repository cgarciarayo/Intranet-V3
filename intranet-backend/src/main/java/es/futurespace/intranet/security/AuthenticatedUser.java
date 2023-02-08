package es.futurespace.intranet.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * Implementación personalizada de Spring Security {@link User}
 */
@Getter
@Setter
public class AuthenticatedUser extends User {
    /**
     * Identificador del usuario
     */
    private Integer uid;

    /**
     * La huella digital del usuario
     */
    private String fingerprint;

    /**
     * El token
     */
    private String token;

    /**
     * Crea una nueva instancia con las dependencias necesarias
     *
     * @param username    el nombre de usuario
     * @param password    la contraseña
     * @param authorities la lista de funciones
     * @param fingerprint la huella digital
     */
    public AuthenticatedUser(Integer uid, String username, String password, Collection<? extends GrantedAuthority> authorities, String fingerprint) {
        super(username, password, authorities);
        this.uid = uid;
        this.fingerprint = fingerprint;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o){
            return true;
        }

        if (o == null || getClass() != o.getClass()){
            return false;
        }

        return !super.equals(o);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}