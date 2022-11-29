package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ValidacionIAsProyectosDTO {

    private Integer idProyecto;

    private Integer idPeriodoImputacion;

    private String nombreProyecto;

    private Integer idTipoActividad;

    private CtTiposActividad tipoActividad;

    private Integer idEstadoImputacion;

    private CtEstadosImputaciones estadoImputacion;

    private String observaciones;

    private Integer idCiaValidador;

    private ValidacionIAsPeriodosDTO periodoImputacion;

    public ValidacionIAsProyectosDTO(Integer idProyecto, Integer idPeriodoImputacion, String nombreProyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion, CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador) {
        this.idProyecto = idProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.nombreProyecto = nombreProyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
    }
}
