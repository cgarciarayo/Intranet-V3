package es.futurespace.intranet.dto.ia;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class EstadoValidacionRTDTO {

    @NotNull
    private Integer idCiaEmpleado;

    private String nombre;

    private List<ProyectoPeriodoDTO> proyectos;
}
