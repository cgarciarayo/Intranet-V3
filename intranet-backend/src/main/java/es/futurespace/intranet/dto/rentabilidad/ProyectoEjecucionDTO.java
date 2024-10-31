package es.futurespace.intranet.dto.rentabilidad;

import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.ToString;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Data
@ToString
public class ProyectoEjecucionDTO implements Serializable {
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idEjecucion;
    @NotNull(message = LogConstants.LOG_ID_NOT_NULL)
    private Integer idTipoCalculoRentabilidad;

    private String descripcion;

    private double valor;

    private boolean editable;

    private Date mes;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProyectoEjecucionDTO that = (ProyectoEjecucionDTO) o;
        return idEjecucion.equals(that.idEjecucion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEjecucion);
    }
}