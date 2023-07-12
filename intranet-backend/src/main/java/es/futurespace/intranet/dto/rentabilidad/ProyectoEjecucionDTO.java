package es.futurespace.intranet.dto.rentabilidad;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Data
@ToString
public class ProyectoEjecucionDTO implements Serializable {
    @NotNull
    private Integer idEjecucion;
    @NotNull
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