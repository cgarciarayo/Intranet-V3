package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ImputacionesProyectoDTO {

    private Integer idProyecto;

    private String cliente;

    private String nombreProyecto;

    private String unidadEjecucion;

    private EmpleadosIaDTO empleados;

    private Integer idEstadoImputacion;

    private List<Float> horasJornada;

    public ImputacionesProyectoDTO() {
    }

    public ImputacionesProyectoDTO(Integer idProyecto, String cliente, String nombreProyecto, String unidadEjecucion, EmpleadosIaDTO empleados, Integer idEstadoImputacion, List<Float> horasJornada) {
        this.idProyecto = idProyecto;
        this.cliente = cliente;
        this.nombreProyecto = nombreProyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.empleados = empleados;
        this.idEstadoImputacion = idEstadoImputacion;
        this.horasJornada = horasJornada;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getNombreProyecto() {
        return nombreProyecto;
    }

    public void setNombreProyecto(String nombreProyecto) {
        this.nombreProyecto = nombreProyecto;
    }

    public String getUnidadEjecucion() {
        return unidadEjecucion;
    }

    public void setUnidadEjecucion(String unidadEjecucion) {
        this.unidadEjecucion = unidadEjecucion;
    }

    public EmpleadosIaDTO getEmpleados() {
        return empleados;
    }

    public void setEmpleados(EmpleadosIaDTO empleados) {
        this.empleados = empleados;
    }

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public List<Float> getHorasJornada() {
        return horasJornada;
    }

    public void setHorasJornada(List<Float> horasJornada) {
        this.horasJornada = horasJornada;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ImputacionesProyectoDTO that = (ImputacionesProyectoDTO) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(cliente, that.cliente) && Objects.equals(nombreProyecto, that.nombreProyecto) && Objects.equals(unidadEjecucion, that.unidadEjecucion) && Objects.equals(empleados, that.empleados) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion) && Objects.equals(horasJornada, that.horasJornada);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, cliente, nombreProyecto, unidadEjecucion, empleados, idEstadoImputacion, horasJornada);
    }

    @Override
    public String toString() {
        return "ImputacionesProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", cliente='" + cliente + '\'' +
                ", nombreProyecto='" + nombreProyecto + '\'' +
                ", unidadEjecucion='" + unidadEjecucion + '\'' +
                ", empleados=" + empleados +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", horasJornada=" + horasJornada +
                '}';
    }
}


