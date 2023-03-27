package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@ToString
public class ProyectoRentabilidadDTO implements Serializable {
    private ProyectoEstadoRentabilidadDTO estadoRentabilidad;
    private Map<Date, List<ProyectoEjecucionDTO>> ejecuciones;
}
