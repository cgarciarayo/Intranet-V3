package es.futurespace.intranet.dto.ia;

import java.util.Objects;

public class IaImputacionesHorasDTO {

    private Integer idImputacionesHoras;

    private Float horas;

    public Integer getIdImputacionesHoras() {
        return idImputacionesHoras;
    }

    public void setIdImputacionesHoras(Integer idImputacionesHoras) {
        this.idImputacionesHoras = idImputacionesHoras;
    }

    public Float getHoras() {
        return horas;
    }

    public void setHoras(Float horas) {
        this.horas = horas;
    }

    public IaImputacionesHorasDTO() {
    }

    public IaImputacionesHorasDTO(Integer idImputacionesHoras, Float horas) {
        this.idImputacionesHoras = idImputacionesHoras;
        this.horas = horas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesHorasDTO that = (IaImputacionesHorasDTO) o;
        return Objects.equals(getIdImputacionesHoras(), that.getIdImputacionesHoras()) && Objects.equals(getHoras(), that.getHoras());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdImputacionesHoras(), getHoras());
    }

    @Override
    public String toString() {
        return "IaImputacionesHorasDTO{" +
                "idImputacionesHoras=" + idImputacionesHoras +
                ", horas=" + horas +
                '}';
    }
}
