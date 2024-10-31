package es.futurespace.intranet.utils.proyectos;

import es.futurespace.intranet.dto.proyectos.FichaProyectoDTO;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

public class ProyectosUtil {

    private ProyectosUtil() {}

    public static PrProyectos generarPrProyectoDesdeFichaProyectoDTO (FichaProyectoDTO fichaProyectoDTO) {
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
        prProyectos.setIdLineasNegocio(fichaProyectoDTO.getIdLineaNegocio() != null ? fichaProyectoDTO.getIdLineaNegocio() : null);
        prProyectos.setIdCiaRT(fichaProyectoDTO.getIdCiaRT());
        prProyectos.setIdCiaSegundoRT(fichaProyectoDTO.getIdCiaSegundoRT());
        prProyectos.setIdCiaRC(fichaProyectoDTO.getIdCiaRC());
        prProyectos.setIdEstadoProyecto(fichaProyectoDTO.getIdEstadoProyecto());
        prProyectos.setIdTipoDesarrollo(fichaProyectoDTO.getIdTipoDesarrollo());
        prProyectos.setIdTipoGestorDocumental(fichaProyectoDTO.getIdTipoGestorDocumental());
        prProyectos.setIdCompania(fichaProyectoDTO.getIdCompania());
        prProyectos.setFechaArranqueProyecto(fichaProyectoDTO.getFechaArranqueProyecto());

        return prProyectos;
    }

    public static FichaProyectoDTO generarFichaProyectoDTODesdePrProyectos (PrProyectos prProyectos) {
        FichaProyectoDTO fichaProyectoDTO = new FichaProyectoDTO();
        fichaProyectoDTO.setIdProyecto(prProyectos.getIdProyecto());
        fichaProyectoDTO.setNombre(prProyectos.getNombre());
        fichaProyectoDTO.setFechaInicio(prProyectos.getFechaInicio());
        fichaProyectoDTO.setFechaFin(prProyectos.getFechaFin());
        fichaProyectoDTO.setFechaGarantia(prProyectos.getFechaGarantia());
        fichaProyectoDTO.setLugar(prProyectos.getLugar());
        fichaProyectoDTO.setObservaciones(prProyectos.getObservaciones());
        fichaProyectoDTO.setIdTipoProyecto(prProyectos.getIdTipoProyecto());
        fichaProyectoDTO.setIdProyectoPadre(prProyectos.getIdProyectoPadre());
        fichaProyectoDTO.setNombreProyectoPadre(prProyectos.getIdProyectoPadre() != null ? prProyectos.getProyectoPadre().getNombre() : null);
        fichaProyectoDTO.setIdCliente(prProyectos.getIdCliente());
        fichaProyectoDTO.setNombreCliente(prProyectos.getCliente() != null ? prProyectos.getCliente().getNombre() : null);
        fichaProyectoDTO.setIdUnidadEjecucion(prProyectos.getIdUnidadEjecucion());
        fichaProyectoDTO.setIdLineaNegocio(prProyectos.getIdLineasNegocio() != null ? prProyectos.getIdLineasNegocio() : null);
        fichaProyectoDTO.setIdCiaRT(prProyectos.getIdCiaRT());
        fichaProyectoDTO.setIdCiaSegundoRT(prProyectos.getIdCiaSegundoRT());
        fichaProyectoDTO.setIdCiaRC(prProyectos.getIdCiaRC());
        fichaProyectoDTO.setIdEstadoProyecto(prProyectos.getIdEstadoProyecto());
        fichaProyectoDTO.setIdTipoDesarrollo(prProyectos.getIdTipoDesarrollo());
        fichaProyectoDTO.setIdTipoGestorDocumental(prProyectos.getIdTipoGestorDocumental());
        fichaProyectoDTO.setIdCompania(prProyectos.getIdCompania());
        fichaProyectoDTO.setNombreCompania(prProyectos.getCompania() != null ? prProyectos.getCompania().getNombre() : null);
        fichaProyectoDTO.setFechaArranqueProyecto(prProyectos.getFechaArranqueProyecto());

        return fichaProyectoDTO;
    }


}
