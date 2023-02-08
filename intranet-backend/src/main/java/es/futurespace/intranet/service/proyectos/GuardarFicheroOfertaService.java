package es.futurespace.intranet.service.proyectos;

import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URISyntaxException;

/**
 * Inferfaz de los metodos que se utilizan para guardar ficheros de oferta en el panel de Proyecto
 */
public interface GuardarFicheroOfertaService {

    ResponseEntity<String> conexion(HttpServletRequest request,
                                    HttpServletResponse response) throws URISyntaxException, IOException;

}
