package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * Interfaz que contiene los metodos para el control de los ficheros de ofertas del panel de proyecto
 */
public interface OfertasService {

    // Método que devuelve las ofertas de un proyecto
    List<PrOfertas> findByProyecto(Integer id, String userLoggedIn) throws IntranetException;

    List<Long> getOfertasProyectoIdOnly(String userLoggedIn);

    // Método que da de baja ofertas en base de datos
    Integer bajaOferta(Integer idOferta, Date fechaBaja, String userLoggedIn) throws Exception;

    //Método para dar de alta ofertas
    List<PrOfertas> altaOferta(PrOfertas oferta, String userLoggedIn) throws Exception;

    // Método para activar las ofertas relativos a un proyecto
    void activarOferta(int idOferta, String userLoggedIn) throws IntranetException;

    // Método que actualiza ofertas
    PrOfertas editarOferta(PrOfertas oferta, String userLoggedIn) throws Exception;

    // Método que devuelve el path adaptado a la oferta
    String parseUrl(PrOfertas oferta);

    PrOfertas validateNOferta(PrOfertas oferta, String userLoggedIn) throws IntranetException;

    String subidaNombreFicheroGuardado(MultipartFile multipartFile) throws IOException;

    Resource descargaFicheroGuardadPorNombre(String nombreFichero) throws IOException;

    PrOfertas validateNVersion(PrOfertas oferta, String userLoggedIn) throws IntranetException;

    PrOfertas validateNRevision(PrOfertas oferta, String userLoggedIn) throws IntranetException;

    PrOfertas validateidResponsableComercial(PrOfertas oferta, String userLoggedIn) throws IntranetException;

}
