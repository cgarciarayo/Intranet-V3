package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.constants.Constants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Log4j2
public class UserDetailsMapper implements UserDetailsContextMapper {

    @Value("${spring.profiles.active:}")
    private String activeProfiles;
    private final EmpleadosRepository empleadosRepository;
    private final SessionRegistry sessionRegistry;

    public UserDetailsMapper(EmpleadosRepository empleadosRepository, SessionRegistry sessionRegistry) {
        this.empleadosRepository = empleadosRepository;
        this.sessionRegistry = sessionRegistry;
    }

    public AuthenticatedUser loadByUsername(String username) {
        Optional<EmEmpleados> userOptional = empleadosRepository.findByEmail(username + "@futurespace.es");
        Date fechaActual = new Date(new java.util.Date().getTime());

        if (userOptional.isEmpty() ||
                (userOptional.get().getFechaBajaCia() != null &&
                        (userOptional.get().getFechaBajaCia().getTime() + 86400000) < fechaActual.getTime())) {
            return new AuthenticatedUser(null, null, null, Collections.emptyList(), null);
        }

        Optional<AuthenticatedUser> userImplOptional = this.sessionRegistry.getAllPrincipals().stream()
                .map(AuthenticatedUser.class::cast)
                .filter(u -> Objects.equals(userOptional.get().getIdCiaEmpleado(), u.getUid()))
                .findFirst();

        if (userImplOptional.isPresent() &&
                !this.sessionRegistry.getAllSessions(userImplOptional.get(), false).isEmpty()) {
            return userImplOptional.get();
        }

        List<GrantedAuthority> authorities = userOptional.get().getRoles()
                .stream()
                .map(role -> new SimpleGrantedAuthority(role.getNombre()))
                .collect(Collectors.toList());

        // Verificar si el usuario no tiene roles y asignar ROLE_USER si es necesario
        if (authorities.isEmpty()) {
            // Comprobar si realmente no hay roles asignados en la base de datos
            if (!empleadosRepository.hasRoles(userOptional.get().getIdCiaEmpleado())) {
                // Insertar el rol por defecto y añadirlo a la lista de autoridades
                empleadosRepository.insertDefaultRole(userOptional.get().getIdCiaEmpleado(), 8); // Asumimos que 8 es el ID para ROLE_USER
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

                // Opcional: Registro de la asignación del rol por defecto
                log.info("ROLE_USER predeterminado asignado al ID de usuario: {}", userOptional.get().getIdCiaEmpleado());
            }
        }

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
