package es.futurespace.intranet.entity.iaMigracion;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

public class PeriodoImputacionesPK implements Serializable {

    @Column(name = "ID_EMPLEADO", nullable = false)
    private Integer idEmpleado;

    @Column(name = "F_INICIO")
    private Date fechaInicio;

    @Column(name = "F_FIN")
    private Date fechaFin;

    public PeriodoImputacionesPK() {
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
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
        PeriodoImputacionesPK that = (PeriodoImputacionesPK) o;
        return Objects.equals(getIdEmpleado(), that.getIdEmpleado()) && Objects.equals(getFechaInicio(), that.getFechaInicio()) && Objects.equals(getFechaFin(), that.getFechaFin());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEmpleado(), getFechaInicio(), getFechaFin());
    }

    @Override
    public String toString() {
        return "PeriodoImputacionesPK{" +
                "idEmpleado=" + idEmpleado +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                '}';
    }
}
