package es.futurespace.intranet.dto.fichajes;

import es.futurespace.intranet.entity.fichajes.AcFichajesHorasTotales;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.util.Pair;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
public class AcFichajesHorasTotalesDTO {

    private Integer idCiaEmpleado;

    private Integer tiempoTotal;

    private List<Pair<String, Integer>> tiempoMes;

    private List<AcFichajesHorasTotales> tiempoDia;

    private Date fechaInicio;

    private Date fechaFin;

    private String nombreCompleto;

    public AcFichajesHorasTotalesDTO(Integer idCiaEmpleado, Integer tiempoTotal, List<Pair<String, Integer>> tiempoMes,
                                     List<AcFichajesHorasTotales> tiempoDia, Date fechaInicio, Date fechaFin, String nombreCompleto) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.tiempoTotal = tiempoTotal;
        this.tiempoMes = tiempoMes;
        this.tiempoDia = tiempoDia;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.nombreCompleto = nombreCompleto;
    }
}
