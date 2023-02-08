package es.futurespace.intranet.controller;

import es.futurespace.intranet.utils.constants.ApiConstants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Clase que devuelve información relacionada con la app o el sistema
 */
@RestController
@RequestMapping(ApiConstants.APPCONTROLLER_PATH)
@Log4j2
public class AppController {

    private final MavenXpp3Reader pomReader = new MavenXpp3Reader();

    /**
     * Metodo REST que devuelve la versión actual del POM
     *
     * @return version del pom
     * @method GET
     * @see "app/home/home.service.js:68"
     */
    @GetMapping(value = ApiConstants.APPCONTROLLER_OBTENERVERSION_PATH)
    public String getVersion() {
        String version = StringUtils.EMPTY;

        //En el war está bloqueado
        /*try (java.io.InputStream is = new FileInputStream("pom.xml")) {
            Model pom = pomReader.read(is);
            version = pom.getVersion();
        } catch (IOException ioe) {
            log.warn("No se ha podido leer el fichero pom. El fichero está bloqueado.\n{}\n{}", ioe.getMessage(), ioe);
        } catch (XmlPullParserException xppe) {
            log.warn("No se ha podido parsear el fichero pom.\n{}\n{}", xppe.getMessage(), xppe);
        }*/

        return version;
    }
}
