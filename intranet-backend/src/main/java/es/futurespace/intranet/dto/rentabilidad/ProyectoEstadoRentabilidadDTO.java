package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ToString
public class ProyectoEstadoRentabilidadDTO implements Serializable {
    @NotNull
    private Double valorOferta;
    @NotNull
    private Double rentabilidadInicial;
    @NotNull
    private Double rentabilidadMinimaObjetivo;
    @NotNull
    private Double rentabilidadActualFinal;
    private Double rentabilidadFechaFin;
}
