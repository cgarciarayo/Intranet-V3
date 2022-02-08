package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.Objects;

public class PeriodoDTO {

    private Date fechaInicio;
    private Date fechaFin;
    private String estado;

    /**contructor por defecto **/
    public PeriodoDTO() {

    }
    /**contructor con parámetros **/
    public PeriodoDTO(Date fechaInicio, Date fechaFin, String estado) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    /** getters y setters **/
    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** equals and hashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PeriodoDTO that = (PeriodoDTO) o;
        return Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(estado, that.estado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fechaInicio, fechaFin, estado);
    }

    /** toString**/
    @Override
    public String toString() {
        return "PeriodoDTO{" +
                "fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estado='" + estado + '\'' +
                '}';
    }
}