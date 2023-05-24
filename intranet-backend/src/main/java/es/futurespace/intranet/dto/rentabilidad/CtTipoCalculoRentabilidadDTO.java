package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

@Data
public class CtTipoCalculoRentabilidadDTO{

    private Integer idTipoCalculoRent;

    private Integer idPuesto;

    private Double costeHora;

    private String descripcion;

    private Integer prioridad;

    private Boolean editable;
}