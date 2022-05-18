package es.futurespace.intranet.entity.mantenimiento;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name="CT_TIPOS_GESTOR_DOCUMENTAL")
public class CtTiposGestorDocumentacion {

    @Id
    @Column(name = "idTipoGestorDocumental", length = 11)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTipoGestorDocumental;

    @Column(name = "descripcion", length = 20, nullable = false)
    private String descripcion;

    public CtTiposGestorDocumentacion() {
    }

    public CtTiposGestorDocumentacion(Integer idTipoGestorDocumental, String descripcion) {
        this.idTipoGestorDocumental = idTipoGestorDocumental;
        this.descripcion = descripcion;
    }

    public Integer getIdTipoGestorDocumental() {
        return idTipoGestorDocumental;
    }

    public void setIdTipoGestorDocumental(Integer idTipoGestorDocumental) {
        this.idTipoGestorDocumental = idTipoGestorDocumental;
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
        CtTiposGestorDocumentacion that = (CtTiposGestorDocumentacion) o;
        return Objects.equals(idTipoGestorDocumental, that.idTipoGestorDocumental) && Objects.equals(descripcion, that.descripcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTipoGestorDocumental, descripcion);
    }

    @Override
    public String toString() {
        return "CtTiposGestorDocumentacion{" +
                "idTipoGestorDocumental=" + idTipoGestorDocumental +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}