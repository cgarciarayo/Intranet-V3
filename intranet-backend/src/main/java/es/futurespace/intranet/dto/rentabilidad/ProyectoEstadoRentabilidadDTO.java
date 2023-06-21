package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;
import lombok.ToString;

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
