package es.futurespace.intranet.entity.iaMigracion;

import javax.persistence.Column;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "EM_PROYECTOS_IMPUTADOS")
public class EmProyectosImputados {

    @EmbeddedId
    private ProyectosImputadosPK id;

    @Column(name = "ID_EMPLEADO_VAL")
    private Integer idEmpleadoValidador;

    @Column(name = "C_ESTADO")
    private String estado;

    @Column(name = "TX_OBSERVACIONES")
    private String observaciones;

    @Column(name = "F_ALTA")
    private java.util.Date fechaAlta;

    @Column(name = "TX_USUALTA")
    private String usuarioAlta;

    @Column(name = "F_MODI")
    private java.util.Date fechaModi;

    @Column(name = "TX_USUMODI")
    private String usuarioModi;

    public EmProyectosImputados() {
    }

    public ProyectosImputadosPK getId() {
        return id;
    }

    public void setId(ProyectosImputadosPK id) {
        this.id = id;
    }

    public Integer getIdEmpleadoValidador() {
        return idEmpleadoValidador;
    }

    public void setIdEmpleadoValidador(Integer idEmpleadoValidador) {
        this.idEmpleadoValidador = idEmpleadoValidador;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public String getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(String usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public String getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(String usuarioModi) {
        this.usuarioModi = usuarioModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmProyectosImputados that = (EmProyectosImputados) o;
        return Objects.equals(getId(), that.getId()) && Objects.equals(getIdEmpleadoValidador(), that.getIdEmpleadoValidador()) && Objects.equals(getEstado(), that.getEstado()) && Objects.equals(getObservaciones(), that.getObservaciones()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getUsuarioAlta(), that.getUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getUsuarioModi(), that.getUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getIdEmpleadoValidador(), getEstado(), getObservaciones(), getFechaAlta(), getUsuarioAlta(), getFechaModi(), getUsuarioModi());
    }

    @Override
    public String toString() {
        return "EmProyectosImputados{" +
                "id=" + id +
                ", idEmpleadoValidador=" + idEmpleadoValidador +
                ", estado='" + estado + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", usuarioAlta='" + usuarioAlta + '\'' +
                ", fechaModi=" + fechaModi +
                ", usuarioModi='" + usuarioModi + '\'' +
                '}';
    }
}
