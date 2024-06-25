package es.futurespace.intranet;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Objects;
import java.util.TimeZone;

@EnableConfigurationProperties
@EnableScheduling
@SpringBootApplication(exclude = {org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration.class})
@PropertySource(value = "file:${IntranetV3File}", ignoreResourceNotFound = true)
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

        log.info("Command line arguments: {}", Arrays.toString(args));

        Environment env = SpringApplication.run(Application.class, args).getEnvironment();

        String protocol = "http";
        if (Objects.equals(env.getProperty("server.ssl.enabled"), "true")) {
            protocol = "https";
        }
        // start trace
        log.info("""
                        
                        ----------------------------------------------------------
                        	\
                        Application '{}' is running! Access URLs:
                        	\
                        Local: 		{}://localhost:{}
                        	\
                        External: 	{}://{}:{}
                        	\
                        Profile(s): 	{}
                        ----------------------------------------------------------\
                        """,
                env.getProperty("spring.application.name"),
                protocol,
                env.getProperty("server.port"),
                protocol,
                InetAddress.getLocalHost().getHostAddress(),
                env.getProperty("server.port"),
                env.getActiveProfiles());
    }

    @PostConstruct
    public void setup() {
        TimeZone timeZone = Calendar.getInstance().getTimeZone();
        TimeZone.setDefault(TimeZone.getTimeZone(timeZone.getID()));

        log.info("Set {} as time zone by default", timeZone.getID());
    }
}