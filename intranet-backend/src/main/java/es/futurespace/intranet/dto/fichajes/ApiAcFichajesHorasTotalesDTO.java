package es.futurespace.intranet.dto.fichajes;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class ApiAcFichajesHorasTotalesDTO {
    Integer idCiaEmpleado;

    Date fechaJornada;

    Integer tiempoTotal;

    Integer estado;
}
