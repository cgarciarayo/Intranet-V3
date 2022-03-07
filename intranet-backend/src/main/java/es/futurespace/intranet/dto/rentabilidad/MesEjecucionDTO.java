package es.futurespace.intranet.dto.rentabilidad;

import java.util.Objects;

public class MesEjecucionDTO {


    private String month;
    private Float earnings;
    private String progress;

    /**Constructor por defecto**/
    public MesEjecucionDTO() {
    }
    /**Constructor con parámetros**/
    public MesEjecucionDTO(String month,Float earnings, String progress) {
        this.month = month;
        this.earnings = earnings;
        this.progress = progress;
    }
    /**Getters and Setters**/
    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Float getEarnings() {
        return earnings;
    }

    public void setEarnings(Float earnings) {
        this.earnings = earnings;
    }

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    /**Equals and HashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MesEjecucionDTO that = (MesEjecucionDTO) o;
        return Objects.equals(month, that.month) && Objects.equals(earnings, that.earnings) && Objects.equals(progress, that.progress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(month, earnings, progress);
    }

    /**toString**/
    @Override
    public String toString() {
        return "MesEjecucionDTO{" +
                "month='" + month + '\'' +
                ", earnings=" + earnings +
                ", progress='" + progress + '\'' +
                '}';
    }
}