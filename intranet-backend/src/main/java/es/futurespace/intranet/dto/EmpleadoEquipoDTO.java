package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

@Data
public class EmpleadoEquipoDTO {

    private Integer idEquipoTrabajo;

    @NotNull
    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private CtOficinas oficina;

    private CtPuestos puesto;

    //private boolean plActivo;

    @NotNull
    private String fechaInicio;

    private Date fechaAlta;

    @NotNull
    private String fechaFin;

    @NotNull
    private Integer dedicacion;

    @NotNull
    private Integer estado;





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

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }
}


