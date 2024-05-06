package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class IaImputacionesProyectosDTO {

    @NotNull
    private Integer idImputacionProyecto;

    private PrProyectos proyecto;

    private CtTiposActividad actividad;

    private CtEstadosImputaciones estadoImputacion;

    private IaPeriodoImputaciones periodoImputacion;

    private List<Float> horas;
}
