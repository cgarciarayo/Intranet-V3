package es.futurespace.intranet.dto.fichajes;

import java.util.Objects;

public class AcFichajesHorasTotalesMesesDTO {

    private String mes;

    private Integer horas;

    public AcFichajesHorasTotalesMesesDTO() {
    }

    public AcFichajesHorasTotalesMesesDTO(String mes, Integer horas) {
        this.mes = mes;
        this.horas = horas;
    }

    public String getMes() { return mes; }

    public void setMes(String mes) { this.mes = mes; }

    public Integer getHoras() { return horas; }

    public void setHoras(Integer horas) { this.horas = horas; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AcFichajesHorasTotalesMesesDTO that = (AcFichajesHorasTotalesMesesDTO) o;
        return Objects.equals(mes, that.mes) && Objects.equals(horas, that.horas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mes, horas);
    }

    @Override
    public String toString() {
        return "AcFichajesHorasTotalesMesesDTO{" +
                "mes='" + mes + '\'' +
                ", horas=" + horas +
                '}';
    }
}
