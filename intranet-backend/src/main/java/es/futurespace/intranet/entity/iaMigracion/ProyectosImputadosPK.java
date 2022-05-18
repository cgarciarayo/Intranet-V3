package es.futurespace.intranet.entity.iaMigracion;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Embeddable
public class ProyectosImputadosPK implements Serializable {

    @Column(name = "ID_EMPLEADO", nullable = false)
    private Integer idEmpleado;

    @Column(name = "ID_PROYECTO", nullable = false)
    private Integer idProyecto;

    @Column(name = "F_INICIO", nullable = false)
    private Date fechaInicio;

    @Column(name = "F_FIN", nullable = false)
    private Date fechaFin;

    public ProyectosImputadosPK() {
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProyectosImputadosPK that = (ProyectosImputadosPK) o;
        return Objects.equals(getIdEmpleado(), that.getIdEmpleado()) && Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getFechaInicio(), that.getFechaInicio()) && Objects.equals(getFechaFin(), that.getFechaFin());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEmpleado(), getIdProyecto(), getFechaInicio(), getFechaFin());
    }

    @Override
    public String toString() {
        return "ProyectosImputadosPK{" +
                "idEmpleado=" + idEmpleado +
                ", idProyecto=" + idProyecto +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                '}';
    }
}
