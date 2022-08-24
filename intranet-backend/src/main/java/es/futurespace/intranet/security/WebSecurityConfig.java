package es.futurespace.intranet.security;

import es.futurespace.intranet.config.CorsFilter;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.jwt.JWTAuthorizationFilter;
import es.futurespace.intranet.security.jwt.JWTAuthenticationFilter;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.data.repository.query.SecurityEvaluationContextExtension;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.annotation.Resource;


@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
  // securedEnabled = true,
  // jsr250Enabled = true,
  prePostEnabled = true)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

  private static final Logger log = LogManager.getLogger(WebSecurityConfig.class);



  @Autowired
  private EmpleadosRepository empleadosRepository;

  @Autowired
  private Environment env;

  @Autowired
  private UserDetailsContextMapper intranetUserDetailsMapper;


  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Override
  public void configure(AuthenticationManagerBuilder auth) throws Exception {
    //Autenticación mediante LDAP
    try {
      log.info("Configuring LDAP authentication");

      /**
      Propiedades necesarias para configuración de la conexión ldap
      */

      String ldapUrl = env.getRequiredProperty("ldap.url");
      String ldapBaseDN = env.getRequiredProperty("ldap.base");
      String ldapManagerDN = env.getRequiredProperty("ldap.manager.dn");
      String ldapManagerPass = env.getRequiredProperty("ldap.manager.password");
      String userSearchFilter = env.getRequiredProperty("ldap.login.search");

      /**
       Configuración de la conexión ldap, descomentar cuando funcione correctamente
       */

      auth
        .ldapAuthentication()
        .contextSource()
        .url(ldapUrl + "/" + ldapBaseDN)
        .managerDn(ldapManagerDN)
        .managerPassword(ldapManagerPass)
        .and()
        .userSearchFilter(userSearchFilter)
        .userDetailsContextMapper(intranetUserDetailsMapper);

    /*
      String encodedPassword =
              new BCryptPasswordEncoder().encode("palvarez");

      auth
              .inMemoryAuthentication()
              .withUser("palvarez")
              .password(encodedPassword )
              .authorities(AuthoritiesConstants.USER, AuthoritiesConstants.ADMIN);
    */
    } catch (Exception e) {
      log.error("Cannot configure the LDAP Authentication", e);
      throw e;
    }
  }

  @Override
  protected void configure(HttpSecurity http) throws Exception {

    JWTAuthenticationFilter jwtAuthenticationFilter = new JWTAuthenticationFilter(authenticationManagerBean());
    jwtAuthenticationFilter.setFilterProcessesUrl("/api/authentication");
    http.addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class);
    http.cors()
            .and().sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and().authorizeRequests()
            .antMatchers("/api/authentication", "/api/token/refresh/**").permitAll()
            // .antMatchers(HttpMethod.POST, "/api/authentication").permitAll()
            //.antMatchers("/api/**").permitAll()
            .anyRequest().authenticated()
            .and()
            .formLogin()
              .defaultSuccessUrl("/intranet/inicio")
              .loginPage("/")
              .loginProcessingUrl("/api/authentication")
              .failureUrl("/?error=true")
            .permitAll()
            .and().csrf().disable()
    // http.authorizeRequests().antMatchers(HttpMethod.POST, "/api/authentication").permitAll();
    // .formLogin()
    // .loginProcessingUrl("/api/authentication")

    /**
    Filtro de peticiones api/authentication
    */
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
    /**
    Filtra peticiones para comprobar la presencia del JWT en el header
    */
            .addFilterBefore(new JWTAuthorizationFilter(empleadosRepository), UsernamePasswordAuthenticationFilter.class);
  }


  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", new CorsConfiguration());
    return source;
  }

  @Bean
  @Override
  public AuthenticationManager authenticationManagerBean() throws Exception{
    return super.authenticationManagerBean();
  }

  @Bean
  public SecurityEvaluationContextExtension securityEvaluationContextExtension() {
    return new SecurityEvaluationContextExtension();
  }
}
