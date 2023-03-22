package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ImputacionHorasDTO implements Serializable {
    private Integer idTipoCalculoRentabilidad;
    private Date mes;
    private float horasImputadas;
}
