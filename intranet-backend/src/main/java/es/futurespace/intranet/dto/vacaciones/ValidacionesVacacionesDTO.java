package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.util.List;

@Data
@NoArgsConstructor
public class ValidacionesVacacionesDTO {

    private List<VcPeriodosVacaciones> periodosVacaciones;

    private SolicitudesVacacionesDTO solicitudesVacaciones;

    private Date fechaInicio;

    private Date fechaFin;

    private String estado;

    private boolean deshabilitado;

    public ValidacionesVacacionesDTO(List<VcPeriodosVacaciones> periodosVacaciones, SolicitudesVacacionesDTO solicitudesVacaciones, Date fechaInicio,
                                     Date fechaFin, String estado,boolean deshabilitado) {
        this.periodosVacaciones = periodosVacaciones;
        this.solicitudesVacaciones = solicitudesVacaciones;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado=estado;
        this.deshabilitado=deshabilitado;
    }
}

