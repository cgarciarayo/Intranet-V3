package es.futurespace.intranet.config;

import es.futurespace.intranet.security.UserValidationInterceptor;
import es.futurespace.intranet.utils.constants.ApiConstants;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class WebConfig implements WebMvcConfigurer {

    private UserValidationInterceptor userValidationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userValidationInterceptor)
                .addPathPatterns(ApiConstants.PATH + "/**") // Añade todas las rutas
                .excludePathPatterns("/authentication");
    }
}
