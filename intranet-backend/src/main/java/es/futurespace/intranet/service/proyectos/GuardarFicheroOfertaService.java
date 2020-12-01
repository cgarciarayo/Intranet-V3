package es.futurespace.intranet.service.proyectos;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;

/**
 * Inferfaz de los metodos que se utilizan para guardar ficheros de oferta en el panel de Proyecto
 *
 * */
public interface GuardarFicheroOfertaService {

    // Conexión para crear la estructura de carpetas
    ResponseEntity<String> conexion(HttpServletRequest request,
                                    HttpServletResponse response) throws URISyntaxException, IOException;

    // Guarda los ficheros de la oferta
    void saveOfertaFromProyecto(Map<String, MultipartFile> files) throws Exception;

    // Obtiene el fichero de la oferta
    ResponseEntity<byte[]> getFicheroOferta
    (HttpServletRequest request, HttpServletResponse response);
}
