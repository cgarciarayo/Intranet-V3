package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;

import java.util.List;
import java.util.Objects;

public class SolicitudesVacacionesDTO {

    private VcPeriodosVacaciones solicitudVacaciones;

    private List<EmEmpleados> validadoresRestantes;

    public VcPeriodosVacaciones getSolicitudVacaciones() {
        return solicitudVacaciones;
    }

    public void setSolicitudVacaciones(VcPeriodosVacaciones solicitudesVacaciones) {
        this.solicitudVacaciones = solicitudesVacaciones;
    }

    public List<EmEmpleados> getValidadoresRestantes() {
        return validadoresRestantes;
    }

    public void setValidadoresRestantes(List<EmEmpleados> validadoresRestantes) {
        this.validadoresRestantes = validadoresRestantes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SolicitudesVacacionesDTO that = (SolicitudesVacacionesDTO) o;
        return Objects.equals(solicitudVacaciones, that.solicitudVacaciones) && Objects.equals(validadoresRestantes, that.validadoresRestantes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(solicitudVacaciones, validadoresRestantes);
    }

    @Override
    public String toString() {
        return "SolicitudesVacacionesDTO{" +
                "solicitudesVacaciones=" + solicitudVacaciones +
                ", validadoresRestantes=" + validadoresRestantes +
                '}';
    }
}
