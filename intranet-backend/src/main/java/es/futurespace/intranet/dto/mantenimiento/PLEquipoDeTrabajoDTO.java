package es.futurespace.intranet.dto.mantenimiento;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;

@Data
public class PLEquipoDeTrabajoDTO {

    @NotNull
    @Getter
    @Setter
    private Integer idCiaEmpleado;

    @Getter
    @Setter
    private String nombreEmpleado;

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
    private Date fechaInicio;

    @Getter
    @Setter
    private Date fechaFin;

    @Getter
    @Setter
    private Integer estado;
}
