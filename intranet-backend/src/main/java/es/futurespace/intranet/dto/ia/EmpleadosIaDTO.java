package es.futurespace.intranet.dto.ia;

import java.util.AbstractMap;

import java.util.List;
import java.util.Objects;

public class EmpleadosIaDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String puesto;

    private String oficina;

    private List<AbstractMap.SimpleEntry<Float, Integer>> horasImputadas;

    private String actividad;

    private List<String> fechaImputacion;

    private Float horasTotales;

    /**
     * Contructor por defecto
     **/
    public EmpleadosIaDTO() {
    }

    /**
     * Contructores con parámetros
     **/
    public EmpleadosIaDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String puesto, String oficina, List<AbstractMap.SimpleEntry<Float, Integer>> horasImputadas, String actividad, List<String> fechaImputacion, Float horasTotales) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.puesto = puesto;
        this.oficina = oficina;
        this.horasImputadas = horasImputadas;
        this.actividad = actividad;
        this.fechaImputacion = fechaImputacion;
        this.horasTotales = horasTotales;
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

    public List<AbstractMap.SimpleEntry<Float, Integer>> getHorasImputadas() {
        return horasImputadas;
    }

    public void setHorasImputadas(List<AbstractMap.SimpleEntry<Float, Integer>> horasImputadas) {
        this.horasImputadas = horasImputadas;
    }

    public String getActividad() {
        return actividad;
    }

    public void setActividad(String actividad) {
        this.actividad = actividad;
    }

    public List<String> getFechaImputacion() {
        return fechaImputacion;
    }

    public void setFechaImputacion(List<String> fechaImputacion) {
        this.fechaImputacion = fechaImputacion;
    }

    public Float getHorasTotales() {
        return horasTotales;
    }

    public void setHorasTotales(Float horasTotales) {
        this.horasTotales = horasTotales;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpleadosIaDTO that = (EmpleadosIaDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(puesto, that.puesto) && Objects.equals(oficina, that.oficina) && Objects.equals(horasImputadas, that.horasImputadas) && Objects.equals(actividad, that.actividad) && Objects.equals(fechaImputacion, that.fechaImputacion) && Objects.equals(horasTotales, that.horasTotales);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, puesto, oficina, horasImputadas, actividad, fechaImputacion, horasTotales);
    }

    @Override
    public String toString() {
        return "EmpleadosIaDTO{" +
                "idCiaEmpleado=" + idCiaEmpleado +
                ", nombre='" + nombre + '\'' +
                ", primerApellido='" + primerApellido + '\'' +
                ", segundoApellido='" + segundoApellido + '\'' +
                ", puesto='" + puesto + '\'' +
                ", oficina='" + oficina + '\'' +
                ", horasImputadas=" + horasImputadas +
                ", actividad='" + actividad + '\'' +
                ", fechaImputacion=" + fechaImputacion +
                ", horasTotales=" + horasTotales +
                '}';
    }
}
