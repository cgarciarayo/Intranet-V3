package es.futurespace.intranet.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/**
 * Clase que devuelve información relacionada con la app o el sistema
 */
@RestController
@RequestMapping("/app")
public class AppController {
    private static final Logger log = LogManager.getLogger(AppController.class);

    private MavenXpp3Reader pomReader = new MavenXpp3Reader();
    private Model pom;
    private static final Properties pomProperties = new Properties();

    /**
     * Metodo REST que devuelve la versión actual del POM
     *
     * @return version del pom
     * @method GET
     * @see "app/home/home.service.js:68"
     */
    @RequestMapping(value = "/getVersion", method = RequestMethod.GET)
    public String getVersion() {
        String version = "";

        //En el war está bloqueado
        try (java.io.InputStream is = new FileInputStream("pom.xml")) {
            pom = pomReader.read(is);
            if (pom.getVersion().startsWith("2")) {
                version = pom.getVersion();
            }
        } catch (IOException ioe) {
            log.warn("No se ha podido leer el fichero pom. El fichero está bloqueado.\n{}\n{}", ioe.getMessage(), ioe);
        } catch (XmlPullParserException xppe) {
            log.warn("No se ha podido parsear el fichero pom.\n{}\n{}", xppe.getMessage(), xppe);
        }

        if (!version.startsWith("2"))
            //en el war no existe
            try {
                pomProperties.load(new FileReader("/servicioco/intranet/tomcat/webapps/ROOT/META-INF/maven/es.futurespace.intranet/intranetv3/pom.properties"));
                if (pomProperties.getProperty("version").startsWith("2")) {
                    version = pomProperties.getProperty("version");
                }
            } catch (
                    IOException ioe) {
                log.error("No se ha podido leer el fichero pom.\n{}\n{}", ioe.getMessage(), ioe);
            } catch (NullPointerException npe) {
                log.error("No se ha podido encontrar el fichero pom.\n{}\n{}", npe.getMessage(), npe);
            }

        if (!version.startsWith("2"))
            try {
                if (this.getClass().getPackage().getImplementationVersion().startsWith("2")) {
                    version = this.getClass().getPackage().getImplementationVersion();
                }
            } catch (NullPointerException npe) {
                log.warn("No se ha podido encontrar el fichero pom.\n{}\n{}", npe.getMessage(), npe);
            }

        return version;
    }
}
