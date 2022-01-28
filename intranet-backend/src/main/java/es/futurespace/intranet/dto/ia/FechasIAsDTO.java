package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.Objects;

public class FechasIAsDTO {

    private String fecha;

    private Float value;

    private String color;

    /** contructor por defecto **/
    public FechasIAsDTO(){

    }

    /** Getters and Setters **/
    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public Float getValue() {
        return value;
    }

    public void setValue(Float value) {
        this.value = value;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }
    /** equals and hashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FechasIAsDTO that = (FechasIAsDTO) o;
        return Objects.equals(fecha, that.fecha) && Objects.equals(value, that.value) && Objects.equals(color, that.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fecha, value, color);
    }
    /** toString **/
    @Override
    public String toString() {
        return "fechasIAsDTO{" +
                "fecha=" + fecha +
                ", value=" + value +
                ", color='" + color + '\'' +
                '}';
    }
}
