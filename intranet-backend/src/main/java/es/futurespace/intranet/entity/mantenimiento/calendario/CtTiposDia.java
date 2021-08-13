package es.futurespace.intranet.entity.mantenimiento.calendario;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name="CT_TIPOS_DIA")
public class CtTiposDia {

    @Id
    @Column(name = "idTipoDia", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoDia;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    public Integer getIdTipoDia() {
        return idTipoDia;
    }

    public void setIdTipoDia(Integer idTipoDia) {
        this.idTipoDia = idTipoDia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CtTiposDia that = (CtTiposDia) o;
        return idTipoDia.equals(that.idTipoDia) && nombre.equals(that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoDia, nombre);
    }

    @Override
    public String toString() {
        return "CtTiposDia{" +
                "idTipoDia=" + idTipoDia +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
