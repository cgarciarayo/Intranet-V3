package es.futurespace.intranet.config;

import es.futurespace.intranet.utils.constants.Constants;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
@Profile(Constants.SPRING_PROFILE_NO_AUTH)
public class NoSecurityConfig extends WebSecurityConfigurerAdapter {

    /**
     * Configurar el {@link HttpSecurity} para desactivar la seguridad
     *
     * @param http el configurador de seguridad http
     * @throws Exception si se produce un error
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .headers().disable()
                .authorizeRequests()
                .antMatchers("/").permitAll()
                .and()
                .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class);
    }
}
