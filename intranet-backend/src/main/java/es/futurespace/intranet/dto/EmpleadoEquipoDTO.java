package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.oficinas.CtOficinas;

import java.util.Objects;

public class EmpleadoEquipoDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private CtOficinas oficina;

    private CtPuestos puesto;

    private String fechaInicio;

    private String fechaFin;

    private Integer dedicacion;

    public EmpleadoEquipoDTO() {
    }

    public EmpleadoEquipoDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, CtOficinas oficina, CtPuestos puesto, String fechaInicio, String fechaFin, Integer dedicacion) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.oficina = oficina;
        this.puesto = puesto;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.dedicacion = dedicacion;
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

    public CtOficinas getOficina() {
        return oficina;
    }

    public void setOficina(CtOficinas oficina) {
        this.oficina = oficina;
    }

    public CtPuestos getPuesto() {
        return puesto;
    }

    public void setPuesto(CtPuestos puesto) {
        this.puesto = puesto;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public Integer getDedicacion() {
        return dedicacion;
    }

    public void setDedicacion(Integer dedicacion) {
        this.dedicacion = dedicacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmpleadoEquipoDTO that = (EmpleadoEquipoDTO) o;
        return Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(nombre, that.nombre) && Objects.equals(primerApellido, that.primerApellido) && Objects.equals(segundoApellido, that.segundoApellido) && Objects.equals(oficina, that.oficina) && Objects.equals(puesto, that.puesto) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCiaEmpleado, nombre, primerApellido, segundoApellido, oficina, puesto, fechaInicio, fechaFin);
    }
}
