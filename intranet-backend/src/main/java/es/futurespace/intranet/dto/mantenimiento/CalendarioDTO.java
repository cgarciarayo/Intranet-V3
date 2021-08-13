package es.futurespace.intranet.dto.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;

import java.util.List;
import java.util.Objects;

public class CalendarioDTO {

    private List<CaCalendarios> listaJornadas;

    private  List<CaCalendarios> listaDias;

    //Getters & Setters

    public List<CaCalendarios> getListaJornadas() {
        return listaJornadas;
    }
    public void setListaJornadas(List<CaCalendarios> listaJornadas) {
        this.listaJornadas = listaJornadas;
    }

    public List<CaCalendarios> getListaDias() {
        return listaDias;
    }
    public void setListaDias(List<CaCalendarios> listaDias) {
        this.listaDias = listaDias;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CalendarioDTO)) return false;
        CalendarioDTO that = (CalendarioDTO) o;
        return Objects.equals(getListaJornadas(), that.getListaJornadas()) && Objects.equals(getListaDias(), that.getListaDias());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getListaJornadas(), getListaDias());
    }

    @Override
    public String toString() {
        return "CalendarioDTO{" +
                "listaJornadas=" + listaJornadas +
                ", listaDias=" + listaDias +
                '}';
    }


}
