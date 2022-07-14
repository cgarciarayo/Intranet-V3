package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.Objects;

public class IAsPasadasDTO {

    private Integer idPeriodoImputacion;
    private Integer idCiaEmpleado;
    private Date fechaInicio;
    private Date fechaFin;
    private Integer idEstadoImputacion;
    private String estadoImputacion;

    /**Constructo por defecto **/
    public IAsPasadasDTO() {
    }
    /** Constructor con parámetros **/
    public IAsPasadasDTO(Integer idPeriodoImputacion, Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstadoImputacion, String estadoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
    }

    /**Getters and Setters **/
    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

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

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public String getEstadoImputacion() {
        return estadoImputacion;
    }

    public void setEstadoImputacion(String estadoImputacion) {
        this.estadoImputacion = estadoImputacion;
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

    /**Equals and HashCode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IAsPasadasDTO that = (IAsPasadasDTO) o;
        return Objects.equals(idPeriodoImputacion, that.idPeriodoImputacion) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion) && Objects.equals(estadoImputacion, that.estadoImputacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPeriodoImputacion, idCiaEmpleado, fechaInicio, fechaFin, idEstadoImputacion, estadoImputacion);
    }
    /**toString **/
    @Override
    public String toString() {
        return "IAsPasadasDTO{" +
                "idPeriodoImputacion=" + idPeriodoImputacion +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", estadoImputacion='" + estadoImputacion + '\'' +
                '}';
    }
}
