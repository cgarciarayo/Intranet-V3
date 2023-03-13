package es.futurespace.intranet.utils.proyectos;

import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.utils.SecurityUtils;

public class ProyectosUtil {

    public static PrProyectos generarPrProyectoDesdeFichaProyectoDTO (FichaProyectoDTO fichaProyectoDTO) throws IntranetException {
        PrProyectos prProyectos = new PrProyectos();
        prProyectos.setIdProyecto(fichaProyectoDTO.getIdProyecto());
        prProyectos.setNombre(fichaProyectoDTO.getNombre().toUpperCase());
        prProyectos.setFechaInicio(fichaProyectoDTO.getFechaInicio());
        prProyectos.setFechaFin(fichaProyectoDTO.getFechaFin());
        prProyectos.setFechaGarantia(fichaProyectoDTO.getFechaGarantia());
        prProyectos.setLugar(fichaProyectoDTO.getLugar());
        prProyectos.setObservaciones(fichaProyectoDTO.getObservaciones());
        prProyectos.setIdTipoProyecto(fichaProyectoDTO.getIdTipoProyecto());
        prProyectos.setIdProyectoPadre(fichaProyectoDTO.getIdProyectoPadre());
        prProyectos.setIdCliente(fichaProyectoDTO.getIdCliente());
        prProyectos.setIdUnidadEjecucion(fichaProyectoDTO.getIdUnidadEjecucion());
        prProyectos.setIdCiaRT(fichaProyectoDTO.getIdCiaRT());
        prProyectos.setIdCiaRC(fichaProyectoDTO.getIdCiaRC());
        prProyectos.setIdEstadoProyecto(fichaProyectoDTO.getIdEstadoProyecto());
        prProyectos.setIdTipoDesarrollo(fichaProyectoDTO.getIdTipoDesarrollo());
        prProyectos.setIdTipoGestorDocumental(fichaProyectoDTO.getIdTipoGestorDocumental());
        prProyectos.setIdCompania(fichaProyectoDTO.getIdCompania());
        prProyectos.setFechaKickOff(fichaProyectoDTO.getFechaKickOff());
        prProyectos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        return prProyectos;
    }
}
