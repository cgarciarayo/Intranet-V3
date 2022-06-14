package es.futurespace.intranet.dto.ia;

import java.util.List;
import java.util.Objects;

public class ImputacionesProyectoDTO {

    private Integer idProyecto;

    private String cliente;

    private String nombreProyecto;

    private String unidadEjecucion;

    private EmpleadosIaDTO empleados;

    private List<Float> horasJornada;

    private Integer idEstadoImputacion;

    /** Contructor por defecto **/
    public ImputacionesProyectoDTO() {
    }

    /** Contructor con parámetros **/
    public ImputacionesProyectoDTO(Integer idProyecto, String cliente, String nombreProyecto, String unidadEjecucion, EmpleadosIaDTO empleados, List<Float> horasJornada) {
        this.idProyecto = idProyecto;
        this.cliente = cliente;
        this.nombreProyecto = nombreProyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.empleados = empleados;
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
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(empleados.getActividad(), that.empleados.getActividad()) && Objects.equals(empleados.getNombre(), that.empleados.getNombre())  && Objects.equals(empleados.getPrimerApellido(), that.empleados.getPrimerApellido())  && Objects.equals(empleados.getSegundoApellido(), that.empleados.getSegundoApellido()) ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, cliente, nombreProyecto, unidadEjecucion, empleados, horasJornada);
    }

    @Override
    public String toString() {
        return "ImputacionesProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", cliente='" + cliente + '\'' +
                ", nombreProyecto='" + nombreProyecto + '\'' +
                ", unidadEjecucion='" + unidadEjecucion + '\'' +
                ", empleados=" + empleados +
                ", horasJornada=" + horasJornada +
                '}';
    }
}


