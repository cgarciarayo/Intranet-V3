package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;

import java.util.List;
import java.util.Objects;

public class ValidacionesVacacionesDTO {

    private List<VcPeriodosVacaciones> periodosVacaciones;
    private VcSolicitudesVacaciones solicitudesVacaciones;

    public ValidacionesVacacionesDTO() { }

    public ValidacionesVacacionesDTO(VcSolicitudesVacaciones solicitudesVacaciones, List<VcPeriodosVacaciones> periodosVacaciones) {
        this.solicitudesVacaciones = solicitudesVacaciones;
        this.periodosVacaciones = periodosVacaciones;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionesVacacionesDTO that = (ValidacionesVacacionesDTO) o;
        return Objects.equals(periodosVacaciones, that.periodosVacaciones) && Objects.equals(solicitudesVacaciones, that.solicitudesVacaciones);
    }

    @Override
    public int hashCode() {
        return Objects.hash(periodosVacaciones, solicitudesVacaciones);
    }

    @Override
    public String toString() {
        return "ValidacionesVacacionesDTO{" +
                "periodosVacaciones=" + periodosVacaciones +
                ", solicitudesVacaciones=" + solicitudesVacaciones +
                '}';
    }
}

