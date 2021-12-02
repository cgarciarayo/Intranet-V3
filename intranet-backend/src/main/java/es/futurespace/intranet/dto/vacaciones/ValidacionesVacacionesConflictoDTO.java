package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import javafx.util.Pair;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesConflictoDTO {
    private PrProyectos proyecto;
    private Integer conflicto;
    private List<Pair<EmEmpleados, VcPeriodosVacaciones>> empleadoPeriodoList;

    public PrProyectos getProyecto() { return proyecto; }

    public void setProyecto(PrProyectos proyecto) { this.proyecto = proyecto; }

    public Integer getConflicto() { return conflicto; }

    public void setConflicto(Integer conflicto) { this.conflicto = conflicto; }

    public List<Pair<EmEmpleados, VcPeriodosVacaciones>> getEmpleadoPeriodoList() { return empleadoPeriodoList; }

    public void setEmpleadoPeriodoList(List<Pair<EmEmpleados, VcPeriodosVacaciones>> empleadoPeriodoList) { this.empleadoPeriodoList = empleadoPeriodoList; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionesVacacionesConflictoDTO that = (ValidacionesVacacionesConflictoDTO) o;
        return Objects.equals(proyecto, that.proyecto) && Objects.equals(conflicto, that.conflicto) && Objects.equals(empleadoPeriodoList, that.empleadoPeriodoList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(proyecto, conflicto, empleadoPeriodoList);
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesConflictoDTO{" +
                "proyecto=" + proyecto +
                ", conflicto=" + conflicto +
                ", empleadoPeriodoList=" + empleadoPeriodoList +
                '}';
    }
}
