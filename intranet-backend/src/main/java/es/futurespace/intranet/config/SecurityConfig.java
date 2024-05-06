package es.futurespace.intranet.config;

import es.futurespace.intranet.security.UserDetailsMapper;
import es.futurespace.intranet.security.XAuthTokenFilter;
import es.futurespace.intranet.utils.constants.Constants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.data.repository.query.SecurityEvaluationContextExtension;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
@Profile("!" + Constants.SPRING_PROFILE_NO_AUTH)
public class SecurityConfig {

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
    @Value("${guest-users.in-memory.standard.madrid.username}")
    private String firstStandardUsername;
    @Value("${guest-users.in-memory.standard.madrid.password}")
    private String firstStandardPassword;
    @Value("${guest-users.in-memory.standard.cuenca.username}")
    private String secondStandardUsername;
    @Value("${guest-users.in-memory.standard.cuenca.password}")
    private String secondStandardPassword;
    @Value("${guest-users.in-memory.pl.username}")
    private String plUsername;
    @Value("${guest-users.in-memory.pl.password}")
    private String plPassword;
    @Value("${guest-users.in-memory.validator.username}")
    private String validatorUsername;
    @Value("${guest-users.in-memory.validator.password}")
    private String validatorPassword;
    @Value("${guest-users.in-memory.rc.username}")
    private String rcUsername;
    @Value("${guest-users.in-memory.rc.password}")
    private String rcPassword;
    @Value("${guest-users.in-memory.director.username}")
    private String directorUsername;
    @Value("${guest-users.in-memory.director.password}")
    private String directorPassword;
    @Value("${guest-users.in-memory.rrhh-admin.username}")
    private String rrhhAdminUsername;
    @Value("${guest-users.in-memory.rrhh-admin.password}")
    private String rrhhAdminPassword;

    public SecurityConfig(UserDetailsMapper userDetailsMapper) {
        this.userDetailsMapper = userDetailsMapper;
    }

    /**
     * Configurar el {@link HttpSecurity} para activar la seguridad
     *
     * @param http el configurador de seguridad http
     * @throws Exception si se produce un error
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement(management -> management
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .authorizeRequests(requests -> requests
                        // estas solicitudes tienen libre acceso
                        .requestMatchers(AuthenticationConfig.getInstance().getIgnoredPaths()).permitAll()
                        // cualquier otra solicitud requiere autenticación
                        .anyRequest().authenticated());

        http
                .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
                .addFilterBefore(new XAuthTokenFilter(userDetailsMapper, AuthenticationConfig.getInstance().getIgnoredPaths()),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }


    @Bean
    public AuthenticationManager authManager(BaseLdapPathContextSource source, AuthenticationManagerBuilder authBuilder) throws Exception {
        log.info("Configuring LDAP authentication");

        LdapBindAuthenticationManagerFactory factory = new LdapBindAuthenticationManagerFactory(source);
        factory.setUserSearchFilter(userSearchFilter);
        factory.setUserDetailsContextMapper(userDetailsMapper);

        return factory.createAuthenticationManager();

    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    LdapTemplate ldapTemplate() {
        return new LdapTemplate(contextSource());
    }

    @Bean
    public LdapContextSource contextSource() {
        LdapContextSource ldapContextSource = new LdapContextSource();
        ldapContextSource.setUrl(ldapUrl);
        ldapContextSource.setBase(ldapBaseDN);
        ldapContextSource.setUserDn(ldapManagerDN);
        ldapContextSource.setPassword(ldapManagerPass);
        ldapContextSource.afterPropertiesSet();
        return ldapContextSource;
    }

    @Bean
    public SecurityEvaluationContextExtension securityEvaluationContextExtension() {
        return new SecurityEvaluationContextExtension();
    }


}
