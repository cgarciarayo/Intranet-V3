package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.constants.Constants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
@Log4j2
public class UserDetailsMapper implements UserDetailsContextMapper {

    @Value("${spring.profiles.active:}")
    private String activeProfiles;
    private final EmpleadosRepository empleadosRepository;
    private final SessionRegistry sessionRegistry;

    @Autowired
    public UserDetailsMapper(EmpleadosRepository empleadosRepository, SessionRegistry sessionRegistry) {
        this.empleadosRepository = empleadosRepository;
        this.sessionRegistry = sessionRegistry;
    }

    public AuthenticatedUser loadByUsername(String username) {
        // construimos el email
        Optional<EmEmpleados> userOptional = empleadosRepository.findByEmailAndFechaBajaCiaNull(username + "@futurespace.es");
        // si no se encuentra al empleado, devolver un usuario sin roles
        if (!userOptional.isPresent()) {
            return new AuthenticatedUser(null, null, null, Collections.emptyList(), null);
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

        //TODO: Eliminar esta comprobación de roles
        String roles = StringUtils.EMPTY;
        for(CtRoles rol : userOptional.get().getRoles()) {
            roles += " " + rol.getNombre();
        }
        log.info(userOptional.get().getEmail() + "-" + roles.trim());

        return new AuthenticatedUser(userOptional.get().getIdCiaEmpleado(), username.toLowerCase(), username.toLowerCase(), authorities, null);
    }

    @Override
    public UserDetails mapUserFromContext(DirContextOperations dirContextOperations, String username, Collection<? extends GrantedAuthority> collection) {
        log.info("Authenticating {}", username);
        AuthenticatedUser user = loadByUsername(username);
        // comprobar si el perfil cargado es sin LDAP
        if (Arrays.asList(activeProfiles.split(",")).contains(Constants.SPRING_PROFILE_NO_LDAP)) {
            return user;
        }
        // comprobar que el UID cargado es el del usuario en cuestión
        if (user.getUid() != Integer.parseInt(dirContextOperations.getStringAttribute("uid"))) {
            return new AuthenticatedUser(null, null, null, Collections.emptyList(), null);
        }
        log.info("Authorities {}", StringUtils.join(user.getAuthorities().stream().map(GrantedAuthority::getAuthority), ", "));
        // devolver usuario autenticado
        return user;
    }

    @Override
    public void mapUserToContext(UserDetails userDetails, DirContextAdapter dirContextAdapter) {
        throw new UnsupportedOperationException("LdapUserDetailsMapper only supports reading from a context. Please use a subclass if mapUserToContext() is required.");
    }
}
