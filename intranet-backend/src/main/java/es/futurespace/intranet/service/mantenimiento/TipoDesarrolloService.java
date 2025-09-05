package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface TipoDesarrolloService {

    /* Devuelve una lista con todos los tipos de desarrollo */
    List<CtTiposDesarrollo> getAllTipoDesarrollo();

    /* Devuelve una lista con los tipos de desarrollo activos */
    List<CtTiposDesarrollo> getAllTipoDesarrolloFiltereActive() throws IntranetException;

    /* Devuelve el tipo de desarrollo con el idTipoDesarrollo asociado */
    CtTiposDesarrollo getTipoDesarrolloById(Integer idTipoDesarrollo) throws IntranetException;

    /* Devuelve el tipo de desarrollo con el nombre asociado */
    CtTiposDesarrollo getTipoDesarrolloByName(String nombre) throws IntranetException;

    /* Crea un tipo de desarrollo con los datos del objeto tipoDesarrolo */
    CtTiposDesarrollo createTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException;

    /* Actualiza el tipo de desarrollo asociado al objeto tipoDesarrollo  */
    CtTiposDesarrollo updateTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException;

    /* Da de baja el tipo de desarrollo asociado al objeto tipoDesarrollo  */
    CtTiposDesarrollo bajaTipoDesarrollo(Integer idTipoDesarrollo) throws IntranetException;

    CtTiposDesarrollo activarTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException;

    Page<CtTiposDesarrollo> findByFechaAltaDesdeOrFechaModiDesde(LocalDateTime fecha, Pageable pageable);
}