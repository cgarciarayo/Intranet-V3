package es.futurespace.intranet;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Calendar;
import java.util.Objects;
import java.util.TimeZone;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import springfox.documentation.swagger2.annotations.EnableSwagger2;

@EnableConfigurationProperties
@EnableScheduling
@EnableSwagger2
@SpringBootApplication(exclude = { org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration.class })
@PropertySources({ @PropertySource(value = "file:${IntranetV3File}", ignoreResourceNotFound = true) }) // Properties
                                                                                                       // para desplegar
                                                                                                       // en tomcat
public class Application {

    /**
     * Instance of logger
     */
    private static final Logger log = LoggerFactory.getLogger(Application.class);

    /**
     * Application's main method
     *
     * @param args the console arguments
     */
    public static void main(String[] args) throws UnknownHostException {
        // Run the app!
        Environment env = SpringApplication.run(Application.class, args).getEnvironment();
        // check if ssl is enabled
        String protocol = "http";
        if (Objects.equals(env.getProperty("server.ssl.enabled"), "true")) {
            protocol = "https";
        }
        // start trace
        log.info("\n----------------------------------------------------------\n\t" +
            "Application '{}' is running! Access URLs:\n\t" +
            "Local: \t\t{}://localhost:{}\n\t" +
            "External: \t{}://{}:{}\n\t" +
            "Profile(s): \t{}\n----------------------------------------------------------",
        env.getProperty("spring.application.name"),
        // REST PORT
        protocol,
        env.getProperty("server.port"),
        protocol,
        InetAddress.getLocalHost().getHostAddress(),
        env.getProperty("server.port"),
        // ACTIVE PROFILES
        env.getActiveProfiles());
    }

    @PostConstruct
    public void setup() {
        // get current TimeZone using getTimeZone method of Calendar class
        TimeZone timeZone = Calendar.getInstance().getTimeZone();
        // Setting Spring Boot SetTimeZone
        TimeZone.setDefault(TimeZone.getTimeZone(timeZone.getID()));

        log.info("Set " + timeZone.getID() + " as time zone by default");
    }
}
