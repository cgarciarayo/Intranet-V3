package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import javafx.util.Pair;

import java.sql.Date;
import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesDTO {

    private List<VcPeriodosVacaciones> periodosVacaciones;
    private VcSolicitudesVacaciones solicitudesVacaciones;
    private List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOList;
    private Date fechaInicio;
    private Date fechaFin;

    public ValidacionesVacacionesDTO() { }

    public ValidacionesVacacionesDTO(VcSolicitudesVacaciones solicitudesVacaciones, List<VcPeriodosVacaciones> periodosVacaciones) {
        this.solicitudesVacaciones = solicitudesVacaciones;
        this.periodosVacaciones = periodosVacaciones;
    }

    public ValidacionesVacacionesDTO(VcSolicitudesVacaciones solicitudesVacaciones, List<VcPeriodosVacaciones> periodosVacaciones,
                                     Date fechaInicio, Date fechaFin) {
        this.solicitudesVacaciones = solicitudesVacaciones;
        this.periodosVacaciones = periodosVacaciones;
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

    public List<ValidacionesVacacionesConflictoDTO> getValidacionesVacacionesConflictoDTOList() { return validacionesVacacionesConflictoDTOList; }

    public void setValidacionesVacacionesConflictoDTOList(List<ValidacionesVacacionesConflictoDTO> validacionesVacacionesConflictoDTOList) { this.validacionesVacacionesConflictoDTOList = validacionesVacacionesConflictoDTOList; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionesVacacionesDTO that = (ValidacionesVacacionesDTO) o;
        return Objects.equals(periodosVacaciones, that.periodosVacaciones) && Objects.equals(solicitudesVacaciones, that.solicitudesVacaciones) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(periodosVacaciones, solicitudesVacaciones, fechaInicio, fechaFin);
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

