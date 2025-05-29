package es.futurespace.intranet.dto.fichajes;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Date;

@Data
@NoArgsConstructor
public class AcFichajesErroneosCreateDTO {

    @NotNull(message = "El ID de usuario es obligatorio")
    private Integer idUsuario;

    @NotNull(message = "El ID del tipo de fichaje es obligatorio")
    private Integer tipoFichajeId;

    @NotNull(message = "El ID del tipo de procedencia es obligatorio")
    private Integer tipoProcedenciaId;

    //Campos Opcionales
    @Size(max = 45, message = "La tarjeta no puede exceder los 45 caracteres")
    private String tarjeta;

    private Date horaFichaje;
}