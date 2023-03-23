package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

@Data
@ToString
public class PuestoDTO implements Serializable {

    private Integer idPuesto;
    private String nombre;

    private Date fechaAlta;

    private Double costeHora;
}
