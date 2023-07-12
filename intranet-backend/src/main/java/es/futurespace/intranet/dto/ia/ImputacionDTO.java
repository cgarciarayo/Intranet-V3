package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@NoArgsConstructor
public class ImputacionDTO {

    @NotNull
    private Integer idProyecto;
    @NotNull
    private Integer idTipoActividad;
    @NotNull
    private Integer idEstado;
    @NotNull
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
