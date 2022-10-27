package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import org.springframework.data.util.Pair;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesConflictoDTO {

    private EmEmpleados empleado;
    private Integer idSolicitudVacaciones;
    private CtEstadosVacaciones estadoVacaciones;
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

    public CtEstadosVacaciones getEstadoVacaciones() {
        return estadoVacaciones;
    }

    public void setEstadoVacaciones(CtEstadosVacaciones estadoVacaciones) {
        this.estadoVacaciones = estadoVacaciones;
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
        return Objects.equals(getEmpleado(), that.getEmpleado()) && Objects.equals(getIdSolicitudVacaciones(), that.getIdSolicitudVacaciones()) && Objects.equals(getEstadoVacaciones(), that.getEstadoVacaciones()) && Objects.equals(getIdProyectos(), that.getIdProyectos()) && Objects.equals(getPeriodosVacaciones(), that.getPeriodosVacaciones());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmpleado(), getIdSolicitudVacaciones(), getEstadoVacaciones(), getIdProyectos(), getPeriodosVacaciones());
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesConflictoDTO{" +
                "empleado=" + empleado +
                ", idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                ", idProyectos=" + idProyectos +
                ", periodosVacaciones=" + periodosVacaciones +
                '}';
    }
}
