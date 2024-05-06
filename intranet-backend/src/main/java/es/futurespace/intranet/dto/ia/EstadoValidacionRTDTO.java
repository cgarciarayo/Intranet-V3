package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import org.hibernate.validator.constraints.UniqueElements;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class EstadoValidacionRTDTO {

    @NotNull(message = LogConstants.LOG_VALIDATEIDCIAEMPLEADO)
    private Integer idCiaEmpleado;

    private String nombre;

    @UniqueElements
    private List<ProyectoPeriodoDTO> proyectos;
}
