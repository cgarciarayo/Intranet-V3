/*package es.futurespace.intranet.config;

import es.futurespace.intranet.utils.constants.Constants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
@Profile(Constants.SPRING_PROFILE_NO_AUTH)
public class NoSecurityConfig {*/

    /**
     * Configurar el {@link HttpSecurity} para desactivar la seguridad
     *
     * @param http el configurador de seguridad http
     * @throws Exception si se produce un error
     */
    /*@Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .headers(headers -> headers.disable())
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/").permitAll())
                .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class);
        return http.build();
    }
}*/
