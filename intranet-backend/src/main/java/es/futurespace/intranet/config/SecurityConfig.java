package es.futurespace.intranet.config;

import es.futurespace.intranet.security.LDAPAuthenticationProvider;
import es.futurespace.intranet.security.NoAuthenticationProvider;
import es.futurespace.intranet.security.UserDetailsMapper;
import es.futurespace.intranet.security.XAuthTokenFilter;
import es.futurespace.intranet.utils.constants.AuthoritiesConstants;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
@Profile("!" + Constants.SPRING_PROFILE_NO_AUTH)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private static final Logger log = LogManager.getLogger(SecurityConfig.class);

    /**
     * La instancia del servicio de detalles del usuario
     */
    private final UserDetailsMapper userDetailsMapper;

    @Value("${spring.profiles.active:}")
    private String activeProfiles;
    @Value("${spring.ldap.urls}")
    private String ldapUrl;
    @Value("${spring.ldap.base}")
    private String ldapBaseDN;
    @Value("${spring.ldap.manager.dn}")
    private String ldapManagerDN;
    @Value("${spring.ldap.manager.password}")
    private String ldapManagerPass;
    @Value("${spring.ldap.login.search}")
    private String userSearchFilter;

    // Usuarios utilizados para pruebas
    @Value("${guest-users.in-memory.standard.username")
    private String standardUsername;
    @Value("${guest-users.in-memory.standard.password")
    private String standardPassword;
    @Value("${guest-users.in-memory.pl.username")
    private String plUsername;
    @Value("${guest-users.in-memory.pl.password")
    private String plPassword;
    @Value("${guest-users.in-memory.validator.username")
    private String validatorUsername;
    @Value("${guest-users.in-memory.validator.password")
    private String validatorPassword;
    @Value("${guest-users.in-memory.rc.username")
    private String rcUsername;
    @Value("${guest-users.in-memory.rc.password")
    private String rcPassword;
    @Value("${guest-users.in-memory.director.username")
    private String directorUsername;
    @Value("${guest-users.in-memory.director.password")
    private String directorPassword;
    @Value("${guest-users.in-memory.rrhh-admin.username")
    private String rrhhAdminUsername;
    @Value("${guest-users.in-memory.rrhh-admin.password")
    private String rrhhAdminPassword;

    @Autowired
    public SecurityConfig(UserDetailsMapper userDetailsMapper) {
        this.userDetailsMapper = userDetailsMapper;
    }

    /**
     * Configurar el {@link HttpSecurity} para activar la seguridad
     *
     * @param http el configurador de seguridad http
     * @throws Exception si se produce un error
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .csrf().disable()
                .authorizeRequests()
                // estas solicitudes tienen libre acceso
                .antMatchers(AuthenticationConfig.getInstance().getIgnoredPaths()).permitAll()
                // cualquier otra solicitud requiere autenticación
                .anyRequest().authenticated();

        http
                .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
                .addFilterBefore(new XAuthTokenFilter(userDetailsMapper, AuthenticationConfig.getInstance().getIgnoredPaths()),
                        UsernamePasswordAuthenticationFilter.class);
    }

    @Override
    public void configure(AuthenticationManagerBuilder auth) throws Exception {
        log.info("Configuring LDAP authentication");

        // inicializamos la autenticación en memoria para usuarios de prueba en entornos que no sean de producción
        if (!Arrays.asList(activeProfiles.split(",")).contains(Constants.SPRING_PROFILE_PRODUCTION)) {
            auth.inMemoryAuthentication()
                    .withUser(standardUsername)
                    .password(passwordEncoder().encode(standardPassword))
                    .roles(AuthoritiesConstants.USER)
                    .and()
                    .withUser(plUsername)
                    .password(passwordEncoder().encode(plPassword))
                    .roles(AuthoritiesConstants.PROJECT_LEADER)
                    .and()
                    .withUser(validatorUsername)
                    .password(passwordEncoder().encode(validatorPassword))
                    .roles(AuthoritiesConstants.VALIDADOR)
                    .and()
                    .withUser(rcUsername)
                    .password(passwordEncoder().encode(rcPassword))
                    .roles(AuthoritiesConstants.RESPONSABLE_COMERCIAL)
                    .and()
                    .withUser(directorUsername)
                    .password(passwordEncoder().encode(directorPassword))
                    .roles(AuthoritiesConstants.DIRECTOR, AuthoritiesConstants.MANAGER)
                    .and()
                    .withUser(rrhhAdminUsername)
                    .password(passwordEncoder().encode(rrhhAdminPassword))
                    .roles(AuthoritiesConstants.RRHH_ADMIN);
        }

        // si estamos en desarrollo, no utilizamos el LDAP, utilizamos un provider que autentique siempre
        if (!Arrays.asList(activeProfiles.split(",")).contains(Constants.SPRING_PROFILE_DEVELOPMENT)) {
            auth
                    .ldapAuthentication()
                    .contextSource()
                    .url(ldapUrl + "/" + ldapBaseDN)
                    .managerDn(ldapManagerDN)
                    .managerPassword(ldapManagerPass)
                    .and()
                    .userSearchFilter(userSearchFilter)
                    .userDetailsContextMapper(userDetailsMapper);
        } else {
            auth.authenticationProvider(fakeAuthenticationProvider());
        }

        auth.objectPostProcessor(new ObjectPostProcessor<Object>() {
            @Override
            public <O> O postProcess(O object) {
                ProviderManager providerManager = (ProviderManager) object;
                Collections.swap(providerManager.getProviders(), 0, 1);
                return object;
            }
        });
    }

    @Bean
    public AuthenticationProvider ldapAuthenticationProvider() {
        return new LDAPAuthenticationProvider(ldapUrl, ldapBaseDN, ldapManagerDN, ldapManagerPass, ldapManagerPass);
    }

    @Bean
    public AuthenticationProvider fakeAuthenticationProvider() {
        return new NoAuthenticationProvider();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public LdapContextSource contextSource() {
        LdapContextSource contextSource = new LdapContextSource();

        contextSource.setUrl(ldapUrl);
        contextSource.setBase(ldapBaseDN);
        contextSource.setUserDn(ldapManagerDN);
        contextSource.setPassword(ldapManagerPass);

        return contextSource;
    }

    @Bean
    public LdapTemplate ldapTemplate() {
        return new LdapTemplate(contextSource());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
