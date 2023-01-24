package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import java.util.List;

@Data
public class InformesProductividadDTO {

    private EmEmpleados empleado;

    private List<EstadosMesDTO> estados;

    private List<ImputacionesSemanalesDTO> imputacionesSemanales;
}
