package es.futurespace.intranet.entity.solicitudes;


import javax.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "CT_ESTADOS_SOLICITUD")
public class CtEstadosSolicitud implements Serializable {

    @Id
    @Column(name = "idEstado", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEstado;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    public CtEstadosSolicitud() {}

    public CtEstadosSolicitud(Integer idEstado, String estado, String descripcion) {
        this.idEstado = idEstado;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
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
        CtEstadosSolicitud that = (CtEstadosSolicitud) o;
        return Objects.equals(idEstado, that.idEstado) && Objects.equals(estado, that.estado) && Objects.equals(descripcion, that.descripcion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEstado, estado, descripcion);
    }

    @Override
    public String toString() {
        return "CtEstadosSolicitud{" +
                "idEstado=" + idEstado +
                ", estado='" + estado + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
