package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.dto.proyectos.PanelProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * Interfaz que contiene los metodos para el control de los ficheros de ofertas del panel de proyecto
 * */
public interface OfertasService {

    // Método para el control de ofertas al guardar un proyecto
    void controlOfertas(PanelProyectoDTO proyectoDTO, Map<String, MultipartFile> fileMap, String userLoggedIn) throws Exception;

    // Método que devuelve las ofertas de un proyecto
    List<Ofertas> findByProyecto(Integer id, String userLoggedIn) throws IntranetException;

    List<Long> getOfertasProyectoIdOnly(String userLoggedIn);

    // Método que inserta las ofertas en base de datos
    ResponseEntity<Ofertas> crearOfertas(List<Ofertas> listaOfertas, PanelProyectoDTO proyectoDTO, String userLoggedIn) throws Exception;

    // Método que da de baja ofertas en base de datos
    ResponseEntity<Integer> bajaOfertas(List<Integer> listaIdOfertas, String userLoggedIn) throws Exception;

    // Método para actualizar ofertas
    ResponseEntity<Void> editarOfertas(List<Ofertas> listaOfertas, String userLoggedIn) throws Exception;

    // Método que devuelve el path adaptado a la oferta
    String parseUrl(Ofertas oferta, PanelProyectoDTO proyectoDTO);

    Ofertas validateNOferta(Ofertas oferta, String userLoggedIn) throws IntranetException;

    Ofertas validateNVersion(Ofertas oferta, String userLoggedIn) throws IntranetException;

    Ofertas validateNRevision(Ofertas oferta, String userLoggedIn) throws IntranetException;

    Ofertas validateidResponsableComercial(Ofertas oferta, String userLoggedIn) throws IntranetException;

}
