package es.futurespace.intranet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.web.WebApplicationInitializer;

/**
 * An opinionated {@link WebApplicationInitializer} to run a {@link SpringApplication}
 * from a traditional WAR deployment. Binds {@link jakarta.servlet.Servlet}, {@link jakarta.servlet.Filter} and
 * {@link org.springframework.boot.web.servlet.ServletContextInitializer} beans from the application context
 * to the server.
 * Esta clase sirve para poder desplegar el WAR en un tomcat externo
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(Application.class);
    }
}
