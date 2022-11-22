package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
public class ValidacionesVacacionesDTO {

    private List<VcPeriodosVacaciones> periodosVacaciones;

    private SolicitudesVacacionesDTO solicitudesVacaciones;

    private Date fechaInicio;

    private Date fechaFin;

    public ValidacionesVacacionesDTO() {
    }

    public ValidacionesVacacionesDTO(List<VcPeriodosVacaciones> periodosVacaciones, SolicitudesVacacionesDTO solicitudesVacaciones, Date fechaInicio, Date fechaFin) {
        this.periodosVacaciones = periodosVacaciones;
        this.solicitudesVacaciones = solicitudesVacaciones;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }
}

