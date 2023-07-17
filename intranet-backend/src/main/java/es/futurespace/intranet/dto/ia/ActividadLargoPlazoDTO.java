package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;

@Data
public class ActividadLargoPlazoDTO {

    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idProyecto;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idTipoActividad;
    @NotNull(message = LogConstants.LOG_HOURS_PER_WEEK_NULL)
    @Max(value=24,message = LogConstants.LOG_WORKDAY_HOURS)
    private Float horas;
}
