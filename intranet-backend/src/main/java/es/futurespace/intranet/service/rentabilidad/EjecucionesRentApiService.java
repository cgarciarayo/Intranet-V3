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
    List<RtEjecucionesRentApiDTO> getEjecucionByIdProyecto(Integer id) throws IntranetException;

    //Ejecucion por id de tipo de rentabilidad
    Page<RtEjecucionesRentApiDTO> getEjecucionByIdRentabilidad(Integer page, Integer size, Integer id) throws IntranetException;

    //Ejecucion por id cia de alta
    List<RtEjecucionesRentApiDTO> getEjecucionByIdCiaAlta(Integer id) throws IntranetException;

    //Ejecucion por id cia de modi
    List<RtEjecucionesRentApiDTO> getEjecucionByIdCiaModi(Integer id) throws IntranetException;

    //Ejecucion por fecha de alta
    List<RtEjecucionesRentApiDTO> getEjecucionByFechaAlta(Date inicio) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPosterior(Date inicio) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPrevia(Date inicio) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRentApiDTO> getEjecucionByFechaModi(Date inicio) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPosterior(Date inicio) throws IntranetException;

    //Ejecucion por fecha de modificacion
    List<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPrevia(Date inicio) throws IntranetException;

    //--ESCRITURA

    //Escritura de un objeto completo
    ResponseEntity<String> publicarEjecucion(RtEjecucionesRent ejecucionesRent, Integer idCiaAlta) throws IntranetException;

    //patcheo
    ResponseEntity<String> patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException, JsonMappingException;

    //Tranformar el objeto en DTO
    RtEjecucionesRentApiDTO mapEjecucionesDTO(RtEjecucionesRent ejecucionesRent);
}

