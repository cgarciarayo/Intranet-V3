package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesDTO {

    private List<VcPeriodosVacaciones> periodosVacaciones;
    private VcSolicitudesVacaciones solicitudesVacaciones;
    private List<VcSolicitudesVacacionesProyecto> solicitudesVacacionesProyectos;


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

    public List<VcSolicitudesVacacionesProyecto> getSolicitudesVacacionesProyectos() {
        return solicitudesVacacionesProyectos;
    }

    public void setSolicitudesVacacionesProyectos(List<VcSolicitudesVacacionesProyecto> solicitudesVacacionesProyectos) {
        this.solicitudesVacacionesProyectos = solicitudesVacacionesProyectos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionesVacacionesDTO that = (ValidacionesVacacionesDTO) o;
        return Objects.equals(getPeriodosVacaciones(), that.getPeriodosVacaciones()) && Objects.equals(getSolicitudesVacaciones(), that.getSolicitudesVacaciones()) && Objects.equals(getSolicitudesVacacionesProyectos(), that.getSolicitudesVacacionesProyectos());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPeriodosVacaciones(), getSolicitudesVacaciones(), getSolicitudesVacacionesProyectos());
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesDTO{" +
                "periodosVacaciones=" + periodosVacaciones +
                ", solicitudesVacaciones=" + solicitudesVacaciones +
                ", solicitudesVacacionesProyectos=" + solicitudesVacacionesProyectos +
                '}';
    }
}

