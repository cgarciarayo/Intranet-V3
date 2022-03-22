package es.futurespace.intranet.entity.iaMigracion;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Embeddable
public class ImputacionesHorasFK implements Serializable {

    @Column(name = "ID_EMPLEADO")
    private Integer idEmpleado;

    @Column(name = "ID_PROYECTO")
    private Integer idProyecto;

    @Column(name = "F_INICIO")
    private Date fechaInicio;

    @Column(name = "F_FIN")
    private Date fechaFin;

    @Column(name = "ID_TIPOACT")
    private Integer idTipoActividad;

    @Column(name = "F_ACTIVIDAD")
    private Date fechaActividad;

    public ImputacionesHorasFK() {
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

    public Integer getIdTipoActividad() {
        return idTipoActividad;
    }

    public void setIdTipoActividad(Integer idTipoActividad) {
        this.idTipoActividad = idTipoActividad;
    }

    public Date getFechaActividad() {
        return fechaActividad;
    }

    public void setFechaActividad(Date fechaActividad) {
        this.fechaActividad = fechaActividad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesHorasFK that = (ImputacionesHorasFK) o;
        return Objects.equals(getIdEmpleado(), that.getIdEmpleado()) && Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getFechaInicio(), that.getFechaInicio()) && Objects.equals(getFechaFin(), that.getFechaFin()) && Objects.equals(getIdTipoActividad(), that.getIdTipoActividad()) && Objects.equals(getFechaActividad(), that.getFechaActividad());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEmpleado(), getIdProyecto(), getFechaInicio(), getFechaFin(), getIdTipoActividad(), getFechaActividad());
    }

    @Override
    public String toString() {
        return "ImputacionesHorasFK{" +
                "idEmpleado=" + idEmpleado +
                ", idProyecto=" + idProyecto +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", idTipoActividad=" + idTipoActividad +
                ", fechaActividad=" + fechaActividad +
                '}';
    }
}
