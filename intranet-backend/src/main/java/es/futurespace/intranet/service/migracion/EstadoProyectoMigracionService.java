package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Interfaz del servicio de estados de proyecto utilizado para la migración al dataverso
 */
public interface EstadoProyectoMigracionService {

    List<CtEstadosProyecto> findAll(Date fechaModificacion, Integer usuarioModification);

    CtEstadosProyecto findById(Integer id) throws IntranetException;

    CtEstadosProyecto update(Integer id, CtEstadosProyecto estadoProyecto, Integer idUsuarioMod) throws IntranetException;

    CtEstadosProyecto create(CtEstadosProyecto estadoProyecto, Integer idUsuarioCreate);

    CtEstadosProyecto patch(Integer id, Map<String, Object> updates, Integer idUsuarioMod) throws IntranetException, JsonMappingException;
}
