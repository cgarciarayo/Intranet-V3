package es.futurespace.intranet.dto.fichajes;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Date;

@Data
@NoArgsConstructor
public class AcFichajesUpdateDTO {

    @NotNull(message = "El ID de empleado (idCiaEmpleado) es obligatorio para la actualización")
    private Integer idCiaEmpleado;

    @NotNull(message = "El ID del tipo de fichaje es obligatorio para la actualización")
    private Integer tipoFichajeId;

    @Size(max = 45, message = "La tarjeta no puede exceder los 45 caracteres")
    private String tarjeta;

    @NotNull(message = "El ID del tipo de procedencia es obligatorio para la actualización")
    private Integer tipoProcedenciaId;

    private Date horaFichaje;
}
