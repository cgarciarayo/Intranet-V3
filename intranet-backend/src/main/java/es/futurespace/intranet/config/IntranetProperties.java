package es.futurespace.intranet.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;

import jakarta.validation.constraints.NotNull;


/**
 * Properties specific to JHipster.
 *
 * <p>
 * Properties are configured in the application.yml file.
 * </p>
 */
//
@Getter
@Component
@Configuration
@ConfigurationProperties(prefix = "intranet", ignoreUnknownFields = false)
public class IntranetProperties {
    // Definición de la constante LOCALHOST
    public static final String LOCALHOST ="localhost";

    private final Async async = new Async();
    private final Http http = new Http();
    private final Cache cache = new Cache();
    private final Mail mail = new Mail();
    private final Security security = new Security();
    private final Swagger swagger = new Swagger();
    private final Metrics metrics = new Metrics();
    private final CorsConfiguration cors = new CorsConfiguration();
    //Añado la declaración de esta propiedad en este punto, y al tener la anotación del getter se generara su metodo get
    private final Logging logging = new Logging();


    @Getter
    @Setter
    public static class Async {
        private int corePoolSize = 2;
        private int maxPoolSize = 50;
        private int queueCapacity = 10000;
    }

    @Getter
    @Setter
    public static class Http {
        private final HttpCache httpCache = new HttpCache();

        @Getter
        @Setter
        public static class HttpCache {//cambio el nombre de cache a httpcache para que no existan dos clases con el mismo nombre
            private int timeToLiveInDays = 1461;
        }
    }

    @Getter
    @Setter
    public static class Cache {
        private int timeToLiveSeconds = 3600;
    }

    @Getter
    @Setter
    public static class Mail {
        private String from = "IntranetBase@localhost";
    }

    @Getter
    @Setter
    public static class Security {
        private final RememberMe rememberMe = new RememberMe();

        @Getter
        @Setter
        public static class RememberMe {
            @NotNull
            private String key;
        }
    }

    @Getter
    @Setter
    public static class Swagger {
        private String title = "IntranetBase API";
        private String description = "IntranetBase API documentation";
        private String version = "0.0.1";
        private String termsOfServiceUrl;
        private String contactName;
        private String contactUrl;
        private String contactEmail;
        private String license;
        private String licenseUrl;
        private Boolean enabled;
    }

    @Getter
    @Setter
    public static class Metrics {
        private final Jmx jmx = new Jmx();
        private final Spark spark = new Spark();
        private final Graphite graphite = new Graphite();
        private final Logs logs = new Logs();

        @Getter
        @Setter
        public static class Jmx {
            private boolean enabled = true;
        }

        @Getter
        @Setter
        public static class Spark {
            private boolean enabled = false;
            private String host = LOCALHOST;
            private int port = 9999;
        }

        @Getter
        @Setter
        public static class Graphite {
            private boolean enabled = false;
            private String host = LOCALHOST;
            private int port = 2003;
            private String prefix = "IntranetBase";
        }

        @Getter
        @Setter
        public static class Logs {
            private boolean enabled = false;
            private long reportFrequency = 60;
        }
    }

    @Getter
    @Setter
    public static class Logging {
        private final Logstash logstash = new Logstash();


        @Getter
        @Setter
        public static class Logstash {
            private boolean enabled = false;
            private String host = LOCALHOST;
            private int port = 5000;
            private int queueSize = 512;
        }
    }

}
