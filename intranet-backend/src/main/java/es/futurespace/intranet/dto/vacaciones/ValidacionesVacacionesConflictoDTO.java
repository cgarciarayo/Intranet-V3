package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import javafx.util.Pair;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesConflictoDTO {

    private EmEmpleados empleado;
    private Integer idSolicitudVacaciones;
    private List<Integer> idProyectos;
    private List<VcPeriodosVacaciones> periodosVacaciones;

    public ValidacionesVacacionesConflictoDTO() {
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public Integer getIdSolicitudVacaciones() {
        return idSolicitudVacaciones;
    }

    public void setIdSolicitudVacaciones(Integer idSolicitudVacaciones) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
    }

    public List<Integer> getIdProyectos() {
        return idProyectos;
    }

    public void setIdProyectos(List<Integer> idProyectos) {
        this.idProyectos = idProyectos;
    }

    public List<VcPeriodosVacaciones> getPeriodosVacaciones() {
        return periodosVacaciones;
    }

    public void setPeriodosVacaciones(List<VcPeriodosVacaciones> periodosVacaciones) {
        this.periodosVacaciones = periodosVacaciones;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionesVacacionesConflictoDTO that = (ValidacionesVacacionesConflictoDTO) o;
        return Objects.equals(getEmpleado(), that.getEmpleado()) && Objects.equals(getIdSolicitudVacaciones(), that.getIdSolicitudVacaciones()) && Objects.equals(getIdProyectos(), that.getIdProyectos()) && Objects.equals(getPeriodosVacaciones(), that.getPeriodosVacaciones());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmpleado(), getIdSolicitudVacaciones(), getIdProyectos(), getPeriodosVacaciones());
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesConflictoDTO{" +
                "empleado=" + empleado +
                ", idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", idProyectos=" + idProyectos +
                ", periodosVacaciones=" + periodosVacaciones +
                '}';
    }
}
