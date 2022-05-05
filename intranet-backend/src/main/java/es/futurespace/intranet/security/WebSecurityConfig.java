package es.futurespace.intranet.security;

import es.futurespace.intranet.config.CorsFilter;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.jwt.JWTAuthenticationFilter;
import es.futurespace.intranet.security.jwt.JWTLoginFilter;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.data.repository.query.SecurityEvaluationContextExtension;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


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
    //Autenticación mediante Directorio Activo
    try {
      log.info("Configuring LDAP authentication");

      // get the required properties to configure the ldap connection
      String ldapUrl = env.getRequiredProperty("ldap.url");
      String ldapBaseDN = env.getRequiredProperty("ldap.base");
      String ldapManagerDN = env.getRequiredProperty("ldap.manager.dn");
      String ldapManagerPass = env.getRequiredProperty("ldap.manager.password");
      String userSearchFilter = env.getRequiredProperty("ldap.login.search");

      // configure the ldap authentication
//      auth
//        .ldapAuthentication()
//        .contextSource()
//        .url(ldapUrl + "/" + ldapBaseDN)
//        .managerDn(ldapManagerDN)
//        .managerPassword(ldapManagerPass)
//        .and()
//        .userSearchFilter(userSearchFilter)
//        .userDetailsContextMapper(intranetUserDetailsMapper);

      String encodedPassword =
              new BCryptPasswordEncoder().encode("root");

      auth
              .inMemoryAuthentication()
              .withUser("root")
              .password(encodedPassword )
              .authorities(AuthoritiesConstants.USER, AuthoritiesConstants.ADMIN);


//
//                auth
//                        .inMemoryAuthentication()
//                        .withUser("rheras")
//                        .password("rheras")
//                        .authorities(AuthoritiesConstants.USER, AuthoritiesConstants.ADMIN);

    } catch (Exception e) {
      log.error("Cannot configure the LDAP Authentication", e);
      throw e;
    }
  }

  @Override
  protected void configure(HttpSecurity http) throws Exception {

    http
//                .cors()
//                .and()
      // .anonymous().disable()
      .authorizeRequests()
      // .antMatchers("/", "/**", "/api/**", "/resources/**", "/static/**", "/public/**").permitAll()
      .and()
      .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
//             /   .and()
      .cors()
      .and()
      .csrf().disable()
      .authorizeRequests()
//                .and()
      // .formLogin()
      // .loginProcessingUrl("/api/authentication")
//                .and()
//                .csrf().disable()
//                .authorizeRequests()
      .antMatchers("/").permitAll()
      .antMatchers(HttpMethod.POST, "/api/authentication").permitAll()
      .and()
      .authorizeRequests()
      .antMatchers("/api/register").permitAll()
      .antMatchers("/api/activate").permitAll()
      .antMatchers("/api/authenticate").permitAll()
      .antMatchers("/api/account/reset_password/init").permitAll()
      .antMatchers("/api/account/reset_password/finish").permitAll()
      //.antMatchers("/api/**").authenticated()
            .antMatchers("/api/**").permitAll()
      .antMatchers("/v2/api-docs/**").permitAll()
      .antMatchers("/configuration/security").permitAll()
      .antMatchers("/configuration/ui").permitAll()
      //.antMatchers("/protected/**").authenticated()
            .antMatchers("/protected/**").permitAll()
      .and()
      // We filter the api/login requests
      .addFilterBefore(new JWTLoginFilter("/api/authentication", authenticationManager()),
        UsernamePasswordAuthenticationFilter.class)
      // And filter other requests to check the presence of JWT in header
      .addFilterBefore(new JWTAuthenticationFilter(empleadosRepository),
        UsernamePasswordAuthenticationFilter.class);
  }
  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", new CorsConfiguration());
    return source;
  }

  @Bean
  public SecurityEvaluationContextExtension securityEvaluationContextExtension() {
    return new SecurityEvaluationContextExtension();
  }
}
