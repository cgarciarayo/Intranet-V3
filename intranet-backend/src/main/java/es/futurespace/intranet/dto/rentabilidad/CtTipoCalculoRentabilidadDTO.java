package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class CtTipoCalculoRentabilidadDTO{

    private Integer idTipoCalculoRent;

    @NotNull
    private Integer idPuesto;

    private Double costeHora;

    private String descripcion;

    private Integer prioridad;

    private Boolean editable;
}