package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class EstadosMesDTO {

    private String month;

    private List<String> estados;

    private List<Float> totalHoras;

    public EstadosMesDTO() {
    }

    public EstadosMesDTO(String month, List<String> estados) {
        this.month = month;
        this.estados = estados;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public List<String> getEstados() {
        return estados;
    }

    public void setEstados(List<String> estados) {
        this.estados = estados;
    }

    public List<Float> getTotalHoras() {
        return totalHoras;
    }

    public void setTotalHoras(List<Float> totalHoras) {
        this.totalHoras = totalHoras;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EstadosMesDTO that = (EstadosMesDTO) o;
        return Objects.equals(getMonth(), that.getMonth()) && Objects.equals(getEstados(), that.getEstados()) && Objects.equals(getTotalHoras(), that.getTotalHoras());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMonth(), getEstados(), getTotalHoras());
    }

    @Override
    public String toString() {
        return "EstadosMesDTO{" +
                "month='" + month + '\'' +
                ", estados=" + estados +
                ", totalHoras=" + totalHoras +
                '}';
    }
}