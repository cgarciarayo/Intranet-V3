package es.futurespace.intranet.dto.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import lombok.Data;
import org.springframework.data.util.Pair;

import java.util.Date;
import java.util.List;

@Data
public class AcFichajesHorasTotalesDTO {

    private Integer idCiaEmpleado;

    private Integer tiempoTotal;

    private List<Pair<String, Integer>> tiempoMes;

    private List<AcFichajesHorasTotales> tiempoDia;

    private Date fechaInicio;

    private Date fechaFin;

    private String nombreCompleto;
}
