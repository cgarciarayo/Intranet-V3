package es.futurespace.intranet.entity.ia;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class empleadosIaDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String puesto;

    private String oficina;

    private List<Float> horasImputadas;

    private String actividad;

    private List<Date> fechaImputacion;

    private List<Integer> idEstadoImputacion;

    public empleadosIaDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String puesto, String oficina, List<Float> horasImputadas, String actividad, List<Date> fechaImputacion, List<Integer> idEstadoImputacion) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.puesto = puesto;
        this.oficina = oficina;
        this.horasImputadas = horasImputadas;
        this.actividad = actividad;
        this.fechaImputacion = fechaImputacion;
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public empleadosIaDTO() {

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

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public List<Float> getHorasImputadas() {
        return horasImputadas;
    }

    public void setHorasImputadas(List<Float> horasImputadas) {
        this.horasImputadas = horasImputadas;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public List<Date> getFechaImputacion() {
        return fechaImputacion;
    }

    public void setFechaImputacion(List<Date> fechaImputacion) {
        this.fechaImputacion = fechaImputacion;
    }

    public List<Integer> getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(List<Integer> idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        empleadosIaDTO that = (empleadosIaDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(puesto, that.puesto) && Objects.equals(oficina, that.oficina) && Objects.equals(horasImputadas, that.horasImputadas) && Objects.equals(actividad, that.actividad) && Objects.equals(fechaImputacion, that.fechaImputacion) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, puesto, oficina, horasImputadas, actividad, fechaImputacion, idEstadoImputacion);
    }

    @Override
    public String toString() {
        return "empleadosIaDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", puesto='" + puesto + '\'' +
                ", oficina='" + oficina + '\'' +
                ", horasImputadas=" + horasImputadas +
                ", actividad='" + actividad + '\'' +
                ", fechaImputacion=" + fechaImputacion +
                ", idEstadoImputacion=" + idEstadoImputacion +
                '}';
    }
}
