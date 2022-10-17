package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Interfaz que contiene los metodos para el control de los ficheros de ofertas del panel de proyecto
 * */
public interface OfertasService {

    // Método para el control de ofertas al guardar un proyecto
    void controlOfertas(PanelProyectoDTO proyectoDTO, Map<String, MultipartFile> fileMap, String userLoggedIn) throws Exception;

    // Método que devuelve las ofertas de un proyecto
    List<PrOfertas> findByProyecto(Integer id, String userLoggedIn) throws IntranetException;

    List<Long> getOfertasProyectoIdOnly(String userLoggedIn);

    // Método que inserta las ofertas en base de datos
    ResponseEntity<PrOfertas> crearOfertas(List<PrOfertas> listaOfertas, PanelProyectoDTO proyectoDTO, String userLoggedIn) throws Exception;

    // Método que da de baja ofertas en base de datos
    Integer bajaOferta(Integer idOfertas, Date fechaBaja, String userLoggedIn) throws Exception;

    //Método para dar de alta ofertas
    public List<PrOfertas> altaOferta(PrOfertas oferta, String userLoggedIn)  throws Exception;

    // Método que actualiza ofertas
    PrOfertas editarOferta(PrOfertas oferta, String userLoggedIn) throws Exception;

    // Método para actualizar ofertas
    ResponseEntity<Void> editarOfertas(List<PrOfertas> listaOfertas, String userLoggedIn) throws Exception;

    // Método que devuelve el path adaptado a la oferta
    String parseUrl(PrOfertas oferta);

    PrOfertas validateNOferta(PrOfertas oferta, String userLoggedIn) throws IntranetException;

    String subidaNombreFicheroGuardado(MultipartFile multipartFile) throws IOException;

    Resource descargaFicheroGuardadPorNombre(String nombreFichero) throws IOException;

    PrOfertas validateNVersion(PrOfertas oferta, String userLoggedIn) throws IntranetException;

    PrOfertas validateNRevision(PrOfertas oferta, String userLoggedIn) throws IntranetException;

    PrOfertas validateidResponsableComercial(PrOfertas oferta, String userLoggedIn) throws IntranetException;

//    ResponseEntity<PrOfertas> actualizarFechaBajaOfertaPorIdOferta(Integer idOferta, Date fechaBaja, String userLoggedIn);

}
