package es.futurespace.intranet.dto.rentabilidad;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ToString
public class ProyectoEstadoRentabilidadDTO implements Serializable {


    private Double valorOferta;

    private Double rentabilidadInicial;

    private Double rentabilidadMinimaObjetivo;

    private Double rentabilidadActualFinal;
    private Double rentabilidadFechaFin;
}
