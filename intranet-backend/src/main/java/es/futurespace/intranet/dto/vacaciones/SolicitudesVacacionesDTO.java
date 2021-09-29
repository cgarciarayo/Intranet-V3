package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;

import java.util.List;
import java.util.Objects;

public class SolicitudesVacacionesDTO {

    private VcSolicitudesVacaciones solicitudVacaciones;

    private List<EmEmpleados> validadoresRestantes;

    public VcSolicitudesVacaciones getSolicitudVacaciones() {
        return solicitudVacaciones;
    }

    public void setSolicitudVacaciones(VcSolicitudesVacaciones solicitudesVacaciones) {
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
