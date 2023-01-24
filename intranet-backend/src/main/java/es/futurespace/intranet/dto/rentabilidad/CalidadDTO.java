package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

@Data
public class CalidadDTO {

    private Integer codigo;

    private String nombre;

    private String fechaInicio;

    private String fechaFin;

    private String fechaGarantia;

    private String estado;

    private Boolean oferta;

    private Boolean pedido;
}
