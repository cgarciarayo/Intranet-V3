package es.futurespace.intranet.entity.proyectos;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Objects;

@Entity
@Table(name="CT_TIPOS_GESTOR_DOCUMENTAL")
public class CtTiposGestorDocumental {
    @Id
    @Column(name="IdTipoGestorDocumental")
    private Integer id;

    @Column(name="descripcion", nullable = false)
    private String descripcion;

    public CtTiposGestorDocumental(Integer id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }

    public CtTiposGestorDocumental() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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
        CtTiposGestorDocumental that = (CtTiposGestorDocumental) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(descripcion, that.descripcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, descripcion);
    }

    @Override
    public String toString() {
        return "TiposGestorDocumental{" +
                "id=" + id +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
