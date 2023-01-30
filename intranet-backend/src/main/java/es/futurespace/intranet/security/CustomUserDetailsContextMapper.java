package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class CustomUserDetailsContextMapper implements UserDetailsContextMapper {
    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsContextMapper.class);

    private final EmpleadosRepository empleadosRepository;
    /**
     * Instancia del registro de sesiones
     */
    private final SessionRegistry sessionRegistry;

    @Autowired
    public CustomUserDetailsContextMapper(EmpleadosRepository empleadosRepository, SessionRegistry sessionRegistry) {
        this.empleadosRepository = empleadosRepository;
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    public UserDetails mapUserFromContext(DirContextOperations dirContextOperations, String username, Collection<? extends GrantedAuthority> collection) {
        log.info("Authenticating {}", username);
        Integer uid = Integer.valueOf(dirContextOperations.getStringAttribute("uid"));
        // construimos el email
        Optional<EmEmpleados> userOptional = empleadosRepository.findByIdCiaEmpleado(uid);
        // si no se encuentra al empleado, devolver un usuario sin roles
        if (!userOptional.isPresent()) {
            return new AuthenticatedUser(null, username.toLowerCase(), username.toLowerCase(), Collections.emptyList(), null);
        }
        // se busca el usuario en el registro de sesión que no esté expirado
        Optional<AuthenticatedUser> userImplOptional = this.sessionRegistry.getAllPrincipals().stream()
                .map(AuthenticatedUser.class::cast)
                .filter(u -> Objects.equals(userOptional.get().getIdCiaEmpleado(), u.getUid()))
                .findFirst();
        // si ya existe un usuario con esta sesión, devolver el usuario con el inicio de sesión
        if (userImplOptional.isPresent() &&
                !this.sessionRegistry.getAllSessions(userImplOptional.get(), false).isEmpty()) {
            return userImplOptional.get();
        }
        // obtenemos los roles del usuario que acaba de iniciar sesión
        List<GrantedAuthority> authorities = userOptional.get().getRoles()
                .stream()
                .map(authority -> new SimpleGrantedAuthority(authority.getNombre()))
                .collect(Collectors.toList());

        log.info("Authorities {}", StringUtils.join(authorities, ", "));

        return new AuthenticatedUser(userOptional.get().getIdCiaEmpleado(), username.toLowerCase(), username.toLowerCase(), authorities, null);
    }

    @Override
    public void mapUserToContext(UserDetails userDetails, DirContextAdapter dirContextAdapter) {

    }
}
