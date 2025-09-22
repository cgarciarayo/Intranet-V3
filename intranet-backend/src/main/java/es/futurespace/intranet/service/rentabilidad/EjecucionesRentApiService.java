package es.futurespace.intranet.service.rentabilidad;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface EjecucionesRentApiService {

    //Todas las ejecuciones
    List<RtEjecucionesRentApiDTO> getAllEjecuciones();

    //Todas las ejecuciones paginadas
    Page<RtEjecucionesRentApiDTO> getAllEjecucionesPageable(Integer page, Integer size);

    //Ejecucion por id de Ejecucion
    RtEjecucionesRent getEjecucionById(Integer id) throws IntranetException;

    //Ejecucion por id de proyecto
    Page<RtEjecucionesRentApiDTO> getEjecucionByIdProyecto(Integer id, Integer page, Integer size) throws IntranetException;

    //Ejecucion por id de tipo de rentabilidad
    Page<RtEjecucionesRentApiDTO> getEjecucionByIdRentabilidad(Integer page, Integer size, Integer id) throws IntranetException;

    //Ejecucion por id cia de alta
    Page<RtEjecucionesRentApiDTO> getEjecucionByIdCiaAlta(Integer id, Integer page, Integer size) throws IntranetException;

    //Ejecucion por id cia de modi
    Page<RtEjecucionesRentApiDTO> getEjecucionByIdCiaModi(Integer id, Integer page, Integer size) throws IntranetException;

    //Ejecucion por fecha de alta
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAlta(Date inicio, Integer page, Integer size) throws IntranetException;

    //Ejecucion por fecha de modificacion
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPosterior(Date inicio, Integer page, Integer size) throws IntranetException;

    //Ejecucion por fecha de modificacion
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPrevia(Date inicio, Integer page, Integer size) throws IntranetException;

    //Ejecucion por fecha de modificacion
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModi(Date inicio, Integer page, Integer size) throws IntranetException;

    //Ejecucion por fecha de modificacion
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPosterior(Date inicio, Integer page, Integer size) throws IntranetException;

    //Ejecucion por fecha de modificacion
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPrevia(Date inicio, Integer page, Integer size) throws IntranetException;

    //Por fecha e id de alta
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaIdCiaAlta(Date inicio,Integer idCiaAlta, Integer page, Integer size) throws IntranetException;

    //Por fecha e id de modi
    Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModiIdCiaModi(Date inicio,Integer idCiaModi, Integer page, Integer size) throws IntranetException;

    //--ESCRITURA

    //Escritura de un objeto completo
    ResponseEntity<RtEjecucionesRent> publicarEjecucion(RtEjecucionesRent ejecucionesRent, Integer idCiaAlta) throws IntranetException;

    //patcheo
    ResponseEntity<RtEjecucionesRent> patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException, JsonMappingException;

    //Tranformar el objeto en DTO
    RtEjecucionesRentApiDTO mapEjecucionesDTO(RtEjecucionesRent ejecucionesRent);

    //Transformación masiva
    Page<RtEjecucionesRentApiDTO> updatePorIdYFecha(RtEjecucionesRentApiDTO ejecucionModificar, Integer id, Date fecha, Integer idModi) throws IntranetException;
}

