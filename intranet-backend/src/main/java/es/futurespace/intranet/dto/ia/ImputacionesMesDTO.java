package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ImputacionesMesDTO {

    private String month;

    private Integer year;

    private List<ImputacionesEstadoYTotalDTO> imputaciones;

    public ImputacionesMesDTO() {
    }

    public ImputacionesMesDTO(String month, Integer year, List<ImputacionesEstadoYTotalDTO> imputaciones) {
        this.month = month;
        this.year = year;
        this.imputaciones = imputaciones;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public List<ImputacionesEstadoYTotalDTO> getImputaciones() {
        return imputaciones;
    }

    public void setImputaciones(List<ImputacionesEstadoYTotalDTO> imputaciones) {
        this.imputaciones = imputaciones;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesMesDTO that = (ImputacionesMesDTO) o;
        return Objects.equals(getMonth(), that.getMonth()) && Objects.equals(getYear(), that.getYear()) && Objects.equals(getImputaciones(), that.getImputaciones());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMonth(), getYear(), getImputaciones());
    }

    @Override
    public String toString() {
        return "ImputacionesMesDTO{" +
                "month='" + month + '\'' +
                ", year='" + year + '\'' +
                ", imputaciones=" + imputaciones +
                '}';
    }

}
