package es.futurespace.intranet.dto.rentabilidad;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class CtTipoCalculoRentabilidadDTO{

    private Integer idTipoCalculoRent;

    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idPuesto;

    private Double costeHora;

    private String descripcion;

    private Integer prioridad;

    private Boolean editable;
}