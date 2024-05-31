package es.futurespace.intranet.config;

import es.futurespace.intranet.security.UserValidationInterceptor;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private UserValidationInterceptor userValidationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userValidationInterceptor)
                .addPathPatterns(ApiConstants.PATH + "/**") // Añade todas las rutas
                .excludePathPatterns("/api/authentication");
    }
}
