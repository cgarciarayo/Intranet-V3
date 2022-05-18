package es.futurespace.intranet.dto;


import java.sql.Date;
import java.util.Objects;

public class SelectorProyectosDTO {

    private Integer idProyecto;

    private String nombre;

    private Date fechaInicio;

    private Date fechaFin;

    private String estadoProyecto;

    public SelectorProyectosDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, String estadoProyecto) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoProyecto = estadoProyecto;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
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

    public String getEstadoProyecto() {
        return estadoProyecto;
    }

    public void setEstadoProyecto(String estadoProyecto) {
        this.estadoProyecto = estadoProyecto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SelectorProyectosDTO that = (SelectorProyectosDTO) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(nombre, that.nombre) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(estadoProyecto, that.estadoProyecto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, nombre, fechaInicio, fechaFin, estadoProyecto);
    }

    @Override
    public String toString() {
        return "SelectorProyectoDTO{" +
                "idProyecto=" + idProyecto +
                ", nombre='" + nombre + '\'' +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estadoProyecto=" + estadoProyecto +
                '}';
    }
}
