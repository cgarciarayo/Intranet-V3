package es.futurespace.intranet.dto.ia;

import java.io.Serializable;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ConsultaEstadoDTO implements Serializable {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private List<LocalDate> fechaInicio;

    private List<Integer> idEstadoImputacion;

    public ConsultaEstadoDTO() {

    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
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

    public List<Integer> getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(List<Integer> idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public List<LocalDate> getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(List<LocalDate> fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public ConsultaEstadoDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, List<LocalDate> fechaInicio, List<Integer> idEstadoImputacion) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.fechaInicio = fechaInicio;
        this.idEstadoImputacion = idEstadoImputacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ConsultaEstadoDTO that = (ConsultaEstadoDTO) o;
        return Objects.equals(getIdCiaEmpleado(), that.getIdCiaEmpleado()) && Objects.equals(getNombre(), that.getNombre()) && Objects.equals(getPrimerApellido(), that.getPrimerApellido()) && Objects.equals(getSegundoApellido(), that.getSegundoApellido()) && Objects.equals(getFechaInicio(), that.getFechaInicio()) && Objects.equals(getIdEstadoImputacion(), that.getIdEstadoImputacion());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdCiaEmpleado(), getNombre(), getPrimerApellido(), getSegundoApellido(), getFechaInicio(), getIdEstadoImputacion());
    }

    @Override
    public String toString() {
        return "ConsultaEstadoDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", idEstadoImputacion=" + idEstadoImputacion +
                '}';
    }
}
