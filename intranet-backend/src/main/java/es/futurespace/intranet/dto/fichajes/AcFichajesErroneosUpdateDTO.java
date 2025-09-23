package es.futurespace.intranet.dto.fichajes;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Size;

import java.util.Date;

@Data
@NoArgsConstructor
public class AcFichajesErroneosUpdateDTO {


    private Integer idUsuario;
    private Integer tipoFichajeId;
    private Integer tipoProcedenciaId;
    @Size(max = 45, message = "La tarjeta no puede exceder los 45 caracteres")
    private String tarjeta;
    private Date horaFichaje;
}
