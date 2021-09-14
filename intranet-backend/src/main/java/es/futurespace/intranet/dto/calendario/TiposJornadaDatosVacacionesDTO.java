package es.futurespace.intranet.dto.calendario;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;

import java.util.List;
import java.util.Objects;

public class TiposJornadaDatosVacacionesDTO {

    private CaCalendariosVacaciones datosVacaciones;

    private List<CaTiposJornadas> tiposJornadasList;

    public CaCalendariosVacaciones getDatosVacaciones() {
        return datosVacaciones;
    }

    public void setDatosVacaciones(CaCalendariosVacaciones datosVacaciones) {
        this.datosVacaciones = datosVacaciones;
    }

    public List<CaTiposJornadas> getTiposJornadasList() {
        return tiposJornadasList;
    }

    public void setTiposJornadasList(List<CaTiposJornadas> tiposJornadasList) {
        this.tiposJornadasList = tiposJornadasList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TiposJornadaDatosVacacionesDTO that = (TiposJornadaDatosVacacionesDTO) o;
        return Objects.equals(datosVacaciones, that.datosVacaciones) && Objects.equals(tiposJornadasList, that.tiposJornadasList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(datosVacaciones, tiposJornadasList);
    }

    @Override
    public String toString() {
        return "TiposJornadaDatosVacacionesDTO{" +
                "datosVacaciones=" + datosVacaciones +
                ", tiposJornadasList=" + tiposJornadasList +
                '}';
    }
}
