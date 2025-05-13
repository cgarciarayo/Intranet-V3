package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.dto.proyectos.ApiPrPoyectosDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

public interface ApiProyectosService {
    ResponseEntity<Page<PrProyectos>> getProyectos(Integer pageNumber, Integer pageSize);

    ResponseEntity<PrProyectos> getProyectoById (Integer idProyecto) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdProyectoPadre (Integer idProyectoPadre, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdUnidadEjecucion(Integer idUnidadEjecucion, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdLineasNegocio(Integer idLineasNegocio, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaInicio (String fechaInicio, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaFin (String fechaFin, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaGarantia(String fechaGarantia, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaRT(Integer idCiaRT, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaSegundoRT (Integer idCiaSegundoRT, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaRC (Integer idCiaRC, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdEstadoProyecto (Integer idEstadoProyecto, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoProyecto (Integer idTipoProyecto, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoDesarrollo (Integer idTipoDesarrollo, Integer pageNumber, Integer pageSize) throws IntranetException;
    ResponseEntity<Page<PrProyectos>> getProyectosByIdCliente (Integer idCliente, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByLugar (String lugar, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByIdTipoGestorDocumental (Integer idTipoGestorDocumental, Integer pageNumber, Integer pageSize) throws IntranetException;
    
    ResponseEntity<Page<PrProyectos>> getProyectosByFechaAlta (String fechaAlta, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaUsuarioAlta (Integer idCiaUsuarioAlta, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaModi (String fechaModi, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByIdCiaUsuarioModi (Integer idCiaUsuarioModi, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByIdCompania (Integer idCompania, Integer pageNumber, Integer pageSize) throws IntranetException;

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaArranqueProyecto (String fechaArranqueProyecto, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaBaja (String fechaBaja, Integer pageNumber, Integer pageSize);

    ResponseEntity<Page<PrProyectos>> getProyectosByFechaModiGE (String fechaModi, Integer pageNumber, Integer pageSize);

    ResponseEntity<PrProyectos> createProyecto(ApiPrPoyectosDTO proyectoDTO) throws IntranetException;

    ResponseEntity<PrProyectos> patchProyecto(Integer idProyecto, ApiPrPoyectosDTO proyectoDTO) throws IntranetException;

}
