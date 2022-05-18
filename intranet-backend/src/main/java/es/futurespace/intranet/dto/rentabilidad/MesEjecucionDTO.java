package es.futurespace.intranet.dto.rentabilidad;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

public class MesEjecucionDTO {

    DateFormat format = new SimpleDateFormat("MMMM-yyyy");

    private String month;
    private Float earnings;
    private Float progress;

    /**
     * Constructor por defecto
     **/
    public MesEjecucionDTO() {
    }

    /**
     * Constructor con parámetros
     **/
    public MesEjecucionDTO(String month, Float earnings, Float progress) {
        this.month = month;
        this.earnings = earnings;
        this.progress = progress;
    }

    /**
     * Getters and Setters
     **/
    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Date getFecha() throws ParseException {
        return format.parse(month);
    }

    public Float getEarnings() {
        return earnings;
    }

    public void setEarnings(Float earnings) {
        this.earnings = earnings;
    }

    public Float getProgress() {
        return progress;
    }

    public void setProgress(Float progress) {
        this.progress = progress;
    }

    /**
     * Equals and HashCode
     **/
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

    /**
     * toString
     **/
    @Override
    public String toString() {
        return "MesEjecucionDTO{" +
                "month='" + month + '\'' +
                ", earnings=" + earnings +
                ", progress='" + progress + '\'' +
                '}';
    }
}