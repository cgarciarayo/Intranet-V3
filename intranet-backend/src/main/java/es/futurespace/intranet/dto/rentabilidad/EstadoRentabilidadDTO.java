package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

@Data
public class EstadoRentabilidadDTO {

    private Integer idProyecto;
    private Double valorOferta;
    private Double rentabilidadInicial;
    private Double rentabilidadMinimaObjetivo;
    private Double rentabilidadActualFinal;
    private Double rentabilidadFechaFin;
}
