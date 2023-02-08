package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Component("userDetailsService")
public class UserDetailsServiceImpl implements UserDetailsService {
    /**
     * Instancia del registrador
     */
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Value("${spring.profiles.active:}")
    private String activeProfiles;

    private final EmpleadosRepository empleadosRepository;

    /**
     * Instancia del registro de sesiones
     */
    private final SessionRegistry sessionRegistry;

    private final LdapTemplate ldapTemplate;

    /**
     * Crea una nueva instancia con las dependencias necesarias
     *
     * @param sessionRegistry la instancia del registro de sesiones
     */
    @Autowired
    public UserDetailsServiceImpl(LdapTemplate ldapTemplate, EmpleadosRepository empleadosRepository, SessionRegistry sessionRegistry) {
        this.ldapTemplate = ldapTemplate;
        this.empleadosRepository = empleadosRepository;
        this.sessionRegistry = sessionRegistry;
    }

    /**
     * Carga los datos de un usuario dado su nombre de usuario
     *
     * @param login el nombre de usuario para cargar sus datos
     * @return los detalles del usuario
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(final String login) {
        log.info("Authenticating {}", login);
        // construimos el email
        Optional<EmEmpleados> userOptional = empleadosRepository.findByEmailAndFechaBajaCiaNull(login + "@futurespace.es");
        // si no se encuentra al empleado, devolver un usuario sin roles
        if (!userOptional.isPresent()) {
            return new AuthenticatedUser(null, login.toLowerCase(), login.toLowerCase(), Collections.emptyList(), null);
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

        if (!Arrays.asList(activeProfiles.split(",")).contains(Constants.SPRING_PROFILE_DEVELOPMENT)) {
            // TODO: Validar con LDAP
        }

        log.info("Authorities {}", StringUtils.join(authorities, ", "));

        return new AuthenticatedUser(userOptional.get().getIdCiaEmpleado(), login.toLowerCase(), login.toLowerCase(), authorities, null);
    }
}
