package es.futurespace.intranet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication (exclude = {org.springframework.boot.autoconfigure.gson.GsonAutoConfiguration.class})
public class Application {

    /**
     * Application's main method
     *
     * @param args the console arguments
     */
    public static void main(String[] args) {
        // Run the app!
        SpringApplication.run(Application.class, args);
    }
}
