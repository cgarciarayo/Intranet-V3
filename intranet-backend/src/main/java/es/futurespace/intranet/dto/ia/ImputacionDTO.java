package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ImputacionDTO {

    private Integer idProyecto;

    private Integer idTipoActividad;

    private Integer idEstado;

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
