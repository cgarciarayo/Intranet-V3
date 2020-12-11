package es.futurespace.intranet.entity.mantenimiento;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Embeddable
public class CalendarioPK implements Serializable {

    //@Temporal(TemporalType.DATE)
    @Column(name = "fechaInicio", nullable = false)
    private Date fechaInicio;
    //@Temporal(TemporalType.DATE)
    @Column(name = "fechaFin", nullable = false)
    private Date fechaFin;
    //Nombre de los dias
    @Column(name = "nombre", nullable = false)
    private String nombre;
    //Id de la oficina de procedencia
    @Column(name="idOficina", nullable = false)
    private Integer idOficina;

    public CalendarioPK() {
    }

    public CalendarioPK(Date fechaInicio, Date fechaFin, String nombre, Integer idOficina) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.nombre = nombre;
        this.idOficina = idOficina;
    }

    //GETTERS & SETTERS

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

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getIdOficina() {
        return idOficina;
    }
    public void setIdOficina(Integer idOficina) {
        this.idOficina = idOficina;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CalendarioPK)) return false;
        CalendarioPK that = (CalendarioPK) o;
        return getFechaInicio().equals(that.getFechaInicio()) &&
                fechaFin.equals(that.fechaFin) &&
                getNombre().equals(that.getNombre()) &&
                getIdOficina().equals(that.getIdOficina());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFechaInicio(), fechaFin, getNombre(), getIdOficina());
    }

    @Override
    public String toString() {
        return "ClCalendarioPK{" +
                "fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", nombre='" + nombre + '\'' +
                ", idOficina='" + idOficina + '\'' +
                '}';
    }
}
