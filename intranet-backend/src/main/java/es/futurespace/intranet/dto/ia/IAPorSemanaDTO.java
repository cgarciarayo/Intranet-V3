package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import lombok.Data;

import java.util.List;

@Data
public class IAPorSemanaDTO {

    private Integer idPeriodoImputacion;

    private CtEstadosImputaciones estadoImputacion;

    private List<IaImputacionesProyectosDTO> imputacionesProyectos;
}
