package es.futurespace.intranet.dto.ia;

import java.util.Objects;

public class ImputacionesEstadoYTotalDTO {

    private String estado;

    private Float totalHoras;

    public ImputacionesEstadoYTotalDTO() {
        this.estado = "Pendiente";
        this.totalHoras = (float) 0;
    }

    public ImputacionesEstadoYTotalDTO(String estado, Float totalHoras) {
        this.estado = estado;
        this.totalHoras = totalHoras;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Float getTotalHoras() {
        return totalHoras;
    }

    public void setTotalHoras(Float totalHoras) {
        this.totalHoras = totalHoras;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesEstadoYTotalDTO that = (ImputacionesEstadoYTotalDTO) o;
        return Objects.equals(getEstado(), that.getEstado()) && Objects.equals(getTotalHoras(), that.getTotalHoras());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEstado(), getTotalHoras());
    }

    @Override
    public String toString() {
        return "ImputacionesEstadoYTotalDTO{" +
                "estado='" + estado + '\'' +
                ", totalHoras=" + totalHoras +
                '}';
    }
}
