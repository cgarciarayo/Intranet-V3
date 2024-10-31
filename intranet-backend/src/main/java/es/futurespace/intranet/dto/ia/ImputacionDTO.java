package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
public class ImputacionDTO {

    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idProyecto;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idTipoActividad;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idEstado;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idImputacionProyecto;

    private List<Float> horas;

    public ImputacionDTO(Integer idProyecto, Integer idTipoActividad, Integer idEstado, Integer idImputacionProyecto, List<Float> horas) {
        this.idProyecto = idProyecto;
        this.idTipoActividad = idTipoActividad;
        this.idEstado = idEstado;
        this.idImputacionProyecto = idImputacionProyecto;
        this.horas = horas;
    }
}
