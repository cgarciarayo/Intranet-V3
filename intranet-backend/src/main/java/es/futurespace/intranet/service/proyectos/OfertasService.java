package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.OfertaDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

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
    Integer bajaOferta(Integer idOferta, String userLoggedIn) throws IntranetException;

    //Método para dar de alta ofertas
    PrOfertas altaOferta(OfertaDTO oferta, MultipartFile file, String userLoggedIn) throws Exception;

    // Método para activar las ofertas relativos a un proyecto
    void activarOferta(int idOferta, String userLoggedIn) throws IntranetException;

    // Método que actualiza ofertas
    void editarOferta(OfertaDTO oferta, MultipartFile file, String userLoggedIn) throws IntranetException;

    Resource descargaFicheroDeOferta(Integer idOferta, String userLoggedIn) throws IntranetException;

    Page<PrOfertas> obtenerOfertasEjCreadasOModificadasDesde(Date fecha, Pageable pageable);
}
