package es.futurespace.intranet.security;

import es.futurespace.intranet.entity.User;
import es.futurespace.intranet.repository.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.ldap.userdetails.LdapAuthoritiesPopulator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Clase utilizada para obtener los roles de la base de datos
 */
@Component("myAuthPopulator")
public class MyAuthoritiesPopulator implements LdapAuthoritiesPopulator {

    @Autowired
    private UserRepository userRepository;
    private static final Logger log = LogManager.getLogger(MyAuthoritiesPopulator.class);

    @Override
    public Collection<? extends GrantedAuthority> getGrantedAuthorities(DirContextOperations userData, String username) {
        List<GrantedAuthority> rolesUsuario = new ArrayList<GrantedAuthority>();

        log.debug("Authenticating {}");
        String lowercaseLogin = username.toLowerCase();
        log.debug("Authenticating {}: " + lowercaseLogin);
        Optional<User> userFromDatabase = userRepository.findOneByLogin(lowercaseLogin);
        User user = userFromDatabase.get();
        System.out.println(user.getLogin());
        if (!user.getActivated()) {
            throw new UserNotActivatedException("El usuario " + lowercaseLogin + " no está activo");
        }
        else {
            rolesUsuario = userFromDatabase.get().getAuthorities().stream()
                    .map(authority -> new SimpleGrantedAuthority(authority.getName()))
                    .collect(Collectors.toList());
        }
        System.out.println("finalizado ");
        System.out.println("ROLES " + rolesUsuario);
        return rolesUsuario;
    }

}