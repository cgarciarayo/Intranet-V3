package es.futurespace.intranet.dto.ia;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class EmpleadoPeriodoDTO {

    @NotNull
    private Integer idCiaEmpleado;
    @NotBlank
    private String nombre;

    private List<PeriodoDTO> periodos;
}
