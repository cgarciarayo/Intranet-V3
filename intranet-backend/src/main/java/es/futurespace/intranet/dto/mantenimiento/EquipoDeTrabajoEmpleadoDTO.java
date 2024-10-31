package es.futurespace.intranet.dto.mantenimiento;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;

@Data
public class EquipoDeTrabajoEmpleadoDTO {

    @NotNull
    @Getter
    @Setter
    private Integer idProyecto;

    @Getter
    @Setter
    private String nombreProyecto;

    @Getter
    @Setter
    private Integer dedicacion;

    @Getter
    @Setter
    private String proyectLeaderProyecto;

    @Getter
    @Setter
    private Date fechaInicio;

    @Getter
    @Setter
    private Date fechaFin;
}
