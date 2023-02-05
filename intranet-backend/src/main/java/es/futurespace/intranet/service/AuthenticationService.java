package es.futurespace.intranet.service;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticatedUser;
import es.futurespace.intranet.security.Token;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);
    /**
     * Instancia del gestor de autenticación
     */
    private final AuthenticationManager authenticationManager;
    /**
     * Instancia del registro de sesiones
     */
    private final SessionRegistry sessionRegistry;
    private final EmpleadosRepository empleadosRepository;

    /**
     * Crea una nueva instancia con las dependencias necesarias
     *
     * @param authenticationManager la instancia del gestor de autenticación
     * @param sessionRegistry       la instancia del registro de sesiones
     */
    @Autowired
    public AuthenticationService(AuthenticationManager authenticationManager, SessionRegistry sessionRegistry, EmpleadosRepository empleadosRepository) {
        this.authenticationManager = authenticationManager;
        this.sessionRegistry = sessionRegistry;
        this.empleadosRepository = empleadosRepository;
    }

    /**
     * Ejecuta la autorización utilizando las credenciales dadas y una semilla aleatoria
     *
     * @param username nombre de usuario
     * @param password contraseña
     * @param seed     semilla aleatoria para generar un token único para las credenciales dadas
     * @return el token generado si la autentificación fue exitosa. En caso contrario, lanza una excepción en tiempo de ejecución
     */
    @Transactional
    public Token authenticate(String username, String password, String seed) throws IntranetException {
        // obtener roles del usuario que está iniciando sesión
        EmEmpleados empleado = empleadosRepository.findByEmailAndFechaBajaCiaNull(username + "@futurespace.es")
                .orElseThrow(() -> new IntranetException(ErroresEnum.UNAUTHORIZED));
        // obtener authorities a partir de los roles
        Set<GrantedAuthority> authorities = empleado.getRoles()
                .stream()
                .map(role -> new SimpleGrantedAuthority(role.getNombre()))
                .collect(Collectors.toSet());

        AuthenticatedUser details = new AuthenticatedUser(empleado.getIdCiaEmpleado(), username, password, authorities, "");

        try {
            // execute the authentication
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(username, password, authorities);
            // try to authenticate. If it fails due to bad credentials, increase attempts and block if necessary
            Authentication authentication = this.authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // generate the token
            Token loginToken = SecurityUtils.createToken(details, seed);

            // get the fingerprint from it
            String loginFingerprint = SecurityUtils.getFingerprintFromToken(loginToken.getTokenString());

            // if takeOver is true, override fingerprint
//            Optional<User> userIsOnline = this.sessionRegistry.getAllPrincipals()
//                    .stream()
//                    .map(User.class::cast)
//                    .filter(principal -> principal.getUsername().split("@")[0].equalsIgnoreCase(username.split("@")[0]))
//                    .findFirst();
//            if (userIsOnline.isPresent() &&
//                    !this.sessionRegistry.getAllSessions(userIsOnline.get(), false).isEmpty()) {
//                // throw an error
//                throw new SessionAuthenticationException("Session already in use");
//            }

            // update to user's token
            details.setFingerprint(loginFingerprint);
            details.setToken(loginToken.getTokenString());
            //Ver si tiene que añadirlo
            this.sessionRegistry.registerNewSession(seed, details);
            // and finally return the user
            return loginToken;
        } catch (BadCredentialsException e) {
            // if a bad credential error is caught, add an attempt, and throw it
            throw new IntranetException(ErroresEnum.UNAUTHORIZED, e);
        }
    }

    /**
     * Ejecuta el cierre de sesión del usuario, eliminando toda su información de sesión
     *
     * @param token el token de autentificación del usuario que sale de la aplicación
     */
    public void disconnect(String token) {
        // get the fingerprint from the token
        String tokenFingerprint = SecurityUtils.getFingerprintFromToken(token);
        String username = SecurityUtils.getUsernameFromToken(token);
        Optional<AuthenticatedUser> authenticatedUserOptional = this.sessionRegistry.getAllPrincipals().stream()
                .map(AuthenticatedUser.class::cast)
                .filter(u -> u.getUsername().equalsIgnoreCase(username) && u.getFingerprint() != null)
                .findFirst();

        if (authenticatedUserOptional.isPresent()
                && Objects.equals(authenticatedUserOptional.get().getFingerprint(), tokenFingerprint)) {
            // so, remove the user from the session registry
            SecurityUtils.removePrincipal(authenticatedUserOptional.get().getUsername(), sessionRegistry);
            authenticatedUserOptional.get().setFingerprint(null);
            authenticatedUserOptional.get().setToken(null);
            // force expiration of logged user
            this.sessionRegistry.getAllSessions(authenticatedUserOptional.get(), false)
                    .forEach(SessionInformation::expireNow);

            log.info("Session disconnected for user: {}", authenticatedUserOptional.get().getUsername());
        }
        // if the fingerprint is not the same, means that the user made a "take over" of the session
        // so, in that case, we cannot remove the user from the session registry nor the fingerprint from the db
    }

    /**
     * Comprueba los usuarios cuyo token ha caducado y los desconecta de la aplicación
     */
    @Scheduled(fixedDelay = 5000)
    void timeout() {
        // find the online users and, for those whose token has expired, logout from the app
        this.sessionRegistry.getAllPrincipals().stream().map(AuthenticatedUser.class::cast)
                .filter(user -> SecurityUtils.tokenExpired(user.getToken()))
                .forEach(user -> {
                    log.info("Session timeout for user: {}", user.getUsername());
                    // so, remove the user from the session registry
                    SecurityUtils.removePrincipal(user.getUsername(), sessionRegistry);
                    user.setFingerprint(null);
                    user.setToken(null);
                });
    }
}
