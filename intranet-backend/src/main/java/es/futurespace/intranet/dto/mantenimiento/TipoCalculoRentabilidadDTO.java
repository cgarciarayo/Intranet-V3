package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

@Data
@ToString
public class TipoCalculoRentabilidadDTO implements Serializable {

    private Integer idTipoCalculoRent;
    private PuestoDTO puesto;
    private String descripcion;
}
