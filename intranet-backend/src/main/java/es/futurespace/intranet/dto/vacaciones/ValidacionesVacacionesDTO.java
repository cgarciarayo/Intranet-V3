package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;

import java.sql.Date;
import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesDTO {

    private List<VcPeriodosVacaciones> periodosVacaciones;
    private VcSolicitudesVacaciones solicitudesVacaciones;
    private Date fechaInicio;
    private Date fechaFin;

    public ValidacionesVacacionesDTO() {
    }

    public ValidacionesVacacionesDTO(List<VcPeriodosVacaciones> periodosVacaciones, VcSolicitudesVacaciones solicitudesVacaciones, Date fechaInicio, Date fechaFin) {
        this.periodosVacaciones = periodosVacaciones;
        this.solicitudesVacaciones = solicitudesVacaciones;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public List<VcPeriodosVacaciones> getPeriodosVacaciones() {
        return periodosVacaciones;
    }

    public void setPeriodosVacaciones(List<VcPeriodosVacaciones> periodosVacaciones) {
        this.periodosVacaciones = periodosVacaciones;
    }

    public VcSolicitudesVacaciones getSolicitudesVacaciones() {
        return solicitudesVacaciones;
    }

    public void setSolicitudesVacaciones(VcSolicitudesVacaciones solicitudesVacaciones) {
        this.solicitudesVacaciones = solicitudesVacaciones;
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

        ValidacionesVacacionesDTO that = (ValidacionesVacacionesDTO) o;

        if (getPeriodosVacaciones() != null ? !getPeriodosVacaciones().equals(that.getPeriodosVacaciones()) : that.getPeriodosVacaciones() != null)
            return false;
        if (getSolicitudesVacaciones() != null ? !getSolicitudesVacaciones().equals(that.getSolicitudesVacaciones()) : that.getSolicitudesVacaciones() != null)
            return false;
        if (getFechaInicio() != null ? !getFechaInicio().equals(that.getFechaInicio()) : that.getFechaInicio() != null)
            return false;
        return getFechaFin() != null ? getFechaFin().equals(that.getFechaFin()) : that.getFechaFin() == null;
    }

    @Override
    public int hashCode() {
        int result = getPeriodosVacaciones() != null ? getPeriodosVacaciones().hashCode() : 0;
        result = 31 * result + (getSolicitudesVacaciones() != null ? getSolicitudesVacaciones().hashCode() : 0);
        result = 31 * result + (getFechaInicio() != null ? getFechaInicio().hashCode() : 0);
        result = 31 * result + (getFechaFin() != null ? getFechaFin().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesDTO{" +
                "periodosVacaciones=" + periodosVacaciones +
                ", solicitudesVacaciones=" + solicitudesVacaciones +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                '}';
    }
}

