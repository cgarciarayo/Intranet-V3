package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import java.util.Date;
import java.util.Objects;

public class ValidacionIAsPeriodosDTO {

    private Integer idPeriodoImputacion;

    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private CtEstadosImputaciones estadoImputacion;

    private Integer idEstadoImputacion;

    private String observaciones;

    private Integer idCiaValidador;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    public ValidacionIAsPeriodosDTO(Integer idPeriodoImputacion, Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, CtEstadosImputaciones estadoImputacion, Integer idEstadoImputacion, String observaciones, Integer idCiaValidador, String nombre, String primerApellido, String segundoApellido) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoImputacion = estadoImputacion;
        this.idEstadoImputacion = idEstadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
    }

    public ValidacionIAsPeriodosDTO() {
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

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

    public CtEstadosImputaciones getEstadoImputacion() {
        return estadoImputacion;
    }

    public void setEstadoImputacion(CtEstadosImputaciones estadoImputacion) {
        this.estadoImputacion = estadoImputacion;
    }

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Integer getIdCiaValidador() {
        return idCiaValidador;
    }

    public void setIdCiaValidador(Integer idCiaValidador) {
        this.idCiaValidador = idCiaValidador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = primerApellido;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        this.segundoApellido = segundoApellido;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionIAsPeriodosDTO that = (ValidacionIAsPeriodosDTO) o;
        return Objects.equals(idPeriodoImputacion, that.idPeriodoImputacion) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(estadoImputacion, that.estadoImputacion) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion) && Objects.equals(observaciones, that.observaciones) && Objects.equals(idCiaValidador, that.idCiaValidador) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPeriodoImputacion, idCiaEmpleado, fechaInicio, fechaFin, estadoImputacion, idEstadoImputacion, observaciones, idCiaValidador, nombre, primerApellido, segundoApellido);
    }

    @Override
    public String toString() {
        return "ValidacionIAsPeriodosDTO{" +
                "idPeriodoImputacion=" + idPeriodoImputacion +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estadoImputacion=" + estadoImputacion +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", observaciones='" + observaciones + '\'' +
                ", idCiaValidador=" + idCiaValidador +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                '}';
    }
}


