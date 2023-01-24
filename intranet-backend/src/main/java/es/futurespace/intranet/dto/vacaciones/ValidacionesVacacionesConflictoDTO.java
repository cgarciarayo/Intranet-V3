package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import lombok.Data;

import java.util.List;

@Data
public class ValidacionesVacacionesConflictoDTO {

    private EmEmpleados empleado;

    private Integer idSolicitudVacaciones;

    private CtEstadosVacaciones estadoVacaciones;

    private List<Integer> idProyectos;

    private List<VcPeriodosVacaciones> periodosVacaciones;
}
