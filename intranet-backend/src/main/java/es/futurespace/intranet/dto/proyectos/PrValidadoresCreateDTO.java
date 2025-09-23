package es.futurespace.intranet.dto.proyectos;


import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

@Data
@NoArgsConstructor
public class PrValidadoresCreateDTO {

    @NotNull(message = "El ID del empleado (idCiaEmpleado) es obligatorio")
    private Integer idCiaEmpleado;

    @NotNull(message = "El ID del proyecto (idProyecto) es obligatorio")
    private Integer idProyecto;

    @NotNull(message = "La fecha de inicio (fechaInicio) es obligatoria")
    private java.sql.Date fechaInicio;

    @NotNull(message = "La fecha de fin (fechaFin) es obligatoria")
    private java.sql.Date fechaFin;


    //Campos Opcionales
    private Integer idCiaUsuarioModi;
    private java.util.Date fechaModi;
    private Integer idCiaUsuarioAlta;
    private java.util.Date fechaAlta;

}