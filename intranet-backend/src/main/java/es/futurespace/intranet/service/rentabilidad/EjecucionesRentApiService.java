package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EjecucionesRentApiService {

    //Todas las ejecuciones
    List<RtEjecucionesRent> getAllEjecuciones();

    //Todas las ejecuciones paginadas
    Page<RtEjecucionesRent> getAllEjecucionesPageable(Pageable pageable);

    //Ejecucion por id de Ejecucion
    RtEjecucionesRent getEjecucionById(Integer id) throws IntranetException;

    //Ejecucion por id de proyecto
    List<RtEjecucionesRent> getEjecucionByIdProyecto(Integer id) throws IntranetException;

    //Ejecucion por id de tipo de rentabilidad
    List<RtEjecucionesRent> getEjecucionByIdRentabilidad(Integer id) throws IntranetException;

    //Ejecucion por id cia de alta
    List<RtEjecucionesRent> getEjecucionByIdCiaAlta(Integer id) throws IntranetException;

    //Ejecucion por id cia de modi
    List<RtEjecucionesRent> getEjecucionByIdCiaModi(Integer id) throws IntranetException;

    //Ejecucion por fecha de alta
    List<RtEjecucionesRent> getEjecucionByFechaAlta(Integer anio, Integer mes, Integer dia) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRent> getEjecucionByFechaAltaPosterior(Integer anio, Integer mes, Integer dia) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRent> getEjecucionByFechaAltaPrevia(Integer anio, Integer mes, Integer dia) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRent> getEjecucionByFechaModi(Integer anio, Integer mes, Integer dia) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRent> getEjecucionByFechaModiPosterior(Integer anio, Integer mes, Integer dia) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRent> getEjecucionByFechaModiPrevia(Integer anio, Integer mes, Integer dia) throws IntranetException;
}
