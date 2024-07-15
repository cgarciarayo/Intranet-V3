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
import org.springframework.ldap.NamingException;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.BaseLdapPathContextSource;
import org.springframework.ldap.core.support.LdapContextSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.data.repository.query.SecurityEvaluationContextExtension;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@Profile("!" + Constants.SPRING_PROFILE_NO_AUTH)
public class SecurityConfig {
    private static final String LOGIN_URL = "/authentication";
    private static final String API_PATH = "/api";
    private static final String INTRANET_PATH = "/intranet";
    private static final Logger log = LogManager.getLogger(SecurityConfig.class);

    /**
     * La instancia del servicio de detalles del usuario
     */
    private final UserDetailsMapper userDetailsMapper;

    @Value("${spring.profiles.active:}")
    private String activeProfile;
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
     * Maneja errores que ocurren durante la configuración de la cadena de filtros de seguridad.
     * Los constructores permiten especificar un mensaje de error y la causa.
     */
    public static class SecurityException extends Exception {
        public SecurityException(final String message) {
            super(message);
        }
        public SecurityException(final String message, final Throwable cause) {
            super(message, cause);
        }
    }

    @Bean
    public SecurityFilterChain filterChain(final HttpSecurity http) throws SecurityException {
        AuthenticationConfig config = SpringContext.getBean(AuthenticationConfig.class);

        try {
            /*if (Constants.SPRING_PROFILE_DEVELOPMENT.equals(activeProfile) || Constants.SPRING_PROFILE_LOCAL.equals(activeProfile)) {
                http.csrf(AbstractHttpConfigurer::disable);
            } else {
                http.csrf(withDefaults());
            }*/
                http
                        .csrf(AbstractHttpConfigurer::disable)
                        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(authorize -> authorize
                                .requestMatchers(config.getIgnoredPaths()).permitAll()
                                .requestMatchers(API_PATH+LOGIN_URL).permitAll()
                                .requestMatchers("/error/**").permitAll()
                                .requestMatchers(API_PATH+"/empleados/loggedIn").permitAll()
                                .requestMatchers(API_PATH+"/communication/**").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/feedreader/getPublicBlogPosts").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/domicilios/empleado/*").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/ia/IAsPasadas/*").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/fichajesOnline/**").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/Solicitudes/SolicitudCambioCuentaBancaria/mostrarCuentaBancariaEmpleado").hasAnyAuthority( "ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/feedreader/getInternalBlogPosts2").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(API_PATH+"/feedreader/getPublicBlogPosts").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/fichaje/**").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/comunicacion/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers(INTRANET_PATH+"/fichajes/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers(INTRANET_PATH+"/ia/semanal").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/ia/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/mantenimiento/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers(INTRANET_PATH+"/oficinas/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers(INTRANET_PATH+"/permisos/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers(INTRANET_PATH+"/proyectos/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/rentabilidad/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/solicitudes/**").hasAuthority("ROLE_ADMIN")
                                .requestMatchers(INTRANET_PATH+"/solicitudes/modificacionCuentaBancaria").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/solicitudes/modificacionDomicilio").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/vacaciones/SolicitudVacacionesEmpleado").hasAuthority("ROLE_USER")
                                .requestMatchers(INTRANET_PATH+"/permisos/SolicitudPermisos").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_COMUNICACION", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/ia/consulta/empleado").hasAnyAuthority("ROLE_USER", "ROLE_COMUNICACION", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .requestMatchers(INTRANET_PATH+"/vacaciones/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_DIRECTOR", "ROLE_RESP_COMERCIAL", "ROLE_VALIDADOR", "ROLE_JEFE_PROYECTO")
                                .anyRequest().authenticated())
                        .addFilterBefore(new XAuthTokenFilter(userDetailsMapper, config.getIgnoredPaths()),
                                UsernamePasswordAuthenticationFilter.class)
                        .formLogin(form -> form
                            .loginPage(LOGIN_URL)
                            .defaultSuccessUrl(INTRANET_PATH+"/inicio", true)
                            .permitAll())
                        .logout(logout -> logout
                            .logoutUrl("/logout")
                            .logoutSuccessUrl(API_PATH+LOGIN_URL)
                            .deleteCookies("JSESSIONID")
                            .invalidateHttpSession(true)
                            .clearAuthentication(true));
            return http.build();

        } catch (Exception e) {
            throw new SecurityException("Error al configurar la cadena de filtros de seguridad.", e);
        }
    }

    @Bean
    public AuthenticationManager authManager(final BaseLdapPathContextSource source, final AuthenticationManagerBuilder authBuilder) throws SecurityException {
        log.info("Configuring LDAP authentication");

        try {
            LdapBindAuthenticationManagerFactory factory = new LdapBindAuthenticationManagerFactory(source);
            factory.setUserSearchFilter(userSearchFilter);
            factory.setUserDetailsContextMapper(userDetailsMapper);

            return factory.createAuthenticationManager();
        } catch (IllegalArgumentException | NamingException e) {
            throw new SecurityException("Error al configurar el gestor de autenticación LDAP.", e);
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public LdapTemplate ldapTemplate() {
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

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(Arrays.asList("http://localhost:8081/", "https://intranetv3des.futurespace.corp/", "https://intranetv3-pre.futurespace.es/", "https://intranetv3-pro.futurespace.es/"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Cache-Control", "Content-Type", "x-auth-token", "x-requested-with", "x-auth-token-renewed"));
        config.setMaxAge(3600L); // 1 hora

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
