package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Interfaz del servicio de líneas de negocio para la migración al dataverso
 */
public interface LineaNegocioMigracionService{
    List<CtLineasNegocio> findAll();
    CtLineasNegocio create(CtLineasNegocio entity, Integer idUsuarioCreate);
    CtLineasNegocio findById(Integer id) throws IntranetException;
    CtLineasNegocio update(Integer id, CtLineasNegocio entity, Integer idUsuarioMod) throws IntranetException;
    CtLineasNegocio patch(Integer id, Map<String, Object> updates, Integer idUsuarioMod) throws IntranetException, JsonMappingException;

    List<CtLineasNegocio> findByFecha(Date fechaModi, Date fechaAlta);
    List<CtLineasNegocio> findByUnidadEjecucion(Integer unidadEjecucionId);
    List<CtLineasNegocio> findByFechaAltaAndIdCiaUsuarioAlta(Date fechaAlta, Integer idCiaUsuarioAlta) throws IntranetException;

    List<CtLineasNegocio> updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("ejecucion") CtLineasNegocio ejecucion) throws IntranetException;
}
