package es.futurespace.intranet.entity.mantenimiento;

import lombok.Data;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Data
@Table(name="CT_TIPOS_CALCULO_RENTABILIDAD")
public class CtTipoCalculoRentabilidad {

    @Id
    @Column(name="idTipoCalculoRentabilidad")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idTipoCalculoRent;

    @Column(name="descripcion", length = 45)
    private String descripcion;

    /** Constructor por defecto**/
    public CtTipoCalculoRentabilidad() {
    }
    /** Constructor con parámetros**/
    public CtTipoCalculoRentabilidad(Integer idTipoCalculoRent, String descripcion) {
        this.idTipoCalculoRent = idTipoCalculoRent;
        this.descripcion = descripcion;
    }
    /** Setters and Getters**/
    public Integer getIdTipoCalculoRent() {
        return idTipoCalculoRent;
    }

    public void setIdTipoCalculoRent(Integer idTipoCalculoRent) {
        this.idTipoCalculoRent = idTipoCalculoRent;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    /**Equals and HashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtTipoCalculoRentabilidad that = (CtTipoCalculoRentabilidad) o;
        return Objects.equals(idTipoCalculoRent, that.idTipoCalculoRent) && Objects.equals(descripcion, that.descripcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoCalculoRent, descripcion);
    }
    /**toString **/
    @Override
    public String toString() {
        return "CtTipoCalculoRentabilidad{" +
                "idTipoCalculoRent=" + idTipoCalculoRent +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}