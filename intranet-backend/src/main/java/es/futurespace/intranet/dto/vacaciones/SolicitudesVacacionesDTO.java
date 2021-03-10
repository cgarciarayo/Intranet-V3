package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;

import java.util.List;
import java.util.Objects;

public class SolicitudesVacacionesDTO {

    private VcSolicitudesVacaciones solicitudVacaciones;

    private List<EmEmpleados> listaPLFaltaValidar;

    public VcSolicitudesVacaciones getSolicitudVacaciones() {
        return solicitudVacaciones;
    }

    public void setSolicitudVacaciones(VcSolicitudesVacaciones solicitudesVacaciones) {
        this.solicitudVacaciones = solicitudesVacaciones;
    }

    public List<EmEmpleados> getListaPLFaltaValidar() {
        return listaPLFaltaValidar;
    }

    public void setListaPLFaltaValidar(List<EmEmpleados> listaPLFaltaValidar) {
        this.listaPLFaltaValidar = listaPLFaltaValidar;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SolicitudesVacacionesDTO that = (SolicitudesVacacionesDTO) o;
        return Objects.equals(solicitudVacaciones, that.solicitudVacaciones) && Objects.equals(listaPLFaltaValidar, that.listaPLFaltaValidar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(solicitudVacaciones, listaPLFaltaValidar);
    }

    @Override
    public String toString() {
        return "SolicitudesVacacionesDTO{" +
                "solicitudesVacaciones=" + solicitudVacaciones +
                ", listaPLFaltaValidar=" + listaPLFaltaValidar +
                '}';
    }
}
