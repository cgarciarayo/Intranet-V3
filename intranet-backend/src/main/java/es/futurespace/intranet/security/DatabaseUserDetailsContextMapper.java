package es.futurespace.intranet.security;


import es.futurespace.intranet.repository.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class DatabaseUserDetailsContextMapper implements UserDetailsContextMapper {
    private static final Logger log = LogManager.getLogger(DatabaseUserDetailsContextMapper.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    public UserDetails mapUserFromContext(DirContextOperations ctx, String username, Collection<? extends GrantedAuthority> authorities) {
        log.info("Map user from Context");
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        log.info(userDetails.getUsername() + userDetails.getAuthorities());
        //return userDetailsService.loadUserByUsername(username);
        return userDetails;
    }

    @Override
    public void mapUserToContext(UserDetails userDetails, DirContextAdapter dirContextAdapter) {
        // Reverse of the above operation. Populates a context object from the supplied user object. Called when saving a user, for example.
        // Not needed since users will be modified / added from an administrator user.
    }

}
