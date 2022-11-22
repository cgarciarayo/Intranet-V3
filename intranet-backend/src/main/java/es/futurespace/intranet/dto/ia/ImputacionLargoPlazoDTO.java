package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
public class ImputacionLargoPlazoDTO {
    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private List<ActividadLargoPlazoDTO> imputaciones;
}
