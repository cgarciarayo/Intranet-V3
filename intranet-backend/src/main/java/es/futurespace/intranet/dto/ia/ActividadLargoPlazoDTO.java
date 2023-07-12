package es.futurespace.intranet.dto.ia;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ActividadLargoPlazoDTO {

    @NotNull
    private Integer idProyecto;
    @NotNull
    private Integer idTipoActividad;
    @NotNull
    private Float horas;
}
