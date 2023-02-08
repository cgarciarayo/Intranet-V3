package es.futurespace.intranet.security;

import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.ldap.filter.Filter;
import org.springframework.ldap.support.LdapUtils;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;

public class LDAPAuthenticationProvider implements AuthenticationProvider {
    private LdapContextSource contextSource;
    private LdapTemplate ldapTemplate;

    private String userSearchFilter;

    public LDAPAuthenticationProvider(String ldapUrl, String ldapBaseDN, String ldapManagerDN, String ldapManagerPass, String userSearchFilter) {
        contextSource = new LdapContextSource();
        contextSource.setUrl(ldapUrl);
        contextSource.setBase(ldapBaseDN);
        contextSource.setPassword(ldapManagerPass);
        contextSource.setUserDn(ldapManagerDN);
        contextSource.afterPropertiesSet();

        this.ldapTemplate = new LdapTemplate(contextSource);
        this.userSearchFilter = userSearchFilter;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        Integer uid = ((AuthenticatedUser) authentication.getPrincipal()).getUid();
        Filter filter = new EqualsFilter("uid", uid);
        boolean authenticate = ldapTemplate.authenticate(LdapUtils.emptyLdapName(), filter.encode(), authentication.getCredentials().toString());
        if (authenticate) {
            UserDetails userDetails = new User(authentication.getName(), authentication.getCredentials().toString()
                    , new ArrayList<>());
            return new UsernamePasswordAuthenticationToken(userDetails, authentication.getCredentials().toString(), new ArrayList<>());
        } else {
            return null;
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}