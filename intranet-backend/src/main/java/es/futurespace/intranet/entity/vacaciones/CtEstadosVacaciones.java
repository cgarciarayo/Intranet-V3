package es.futurespace.intranet.entity.vacaciones;

import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "CT_ESTADOS_VACACIONES")
public class CtEstadosVacaciones implements Serializable {

    @Id
    @Column(name = "idEstadoVacaciones", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstadoVacaciones;

    @Column(name="estado", length = 20)
    @Type(type = "string")
    private String estado;

    @Column(name="descripcion", length = 60)
    @Type(type = "string")
    private String descripcion;

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }

    public void setIdEstadoVacaciones(Integer idEstadoVacaciones) {
        this.idEstadoVacaciones = idEstadoVacaciones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtEstadosVacaciones that = (CtEstadosVacaciones) o;
        return Objects.equals(idEstadoVacaciones, that.idEstadoVacaciones) && Objects.equals(estado, that.estado) && Objects.equals(descripcion, that.descripcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEstadoVacaciones, estado, descripcion);
    }

    @Override
    public String toString() {
        return "CtEstadosVacaciones{" +
                "idEstadoVacaciones=" + idEstadoVacaciones +
                ", estado='" + estado + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
