package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.util.Objects;

public class ValidacionIAsProyectosDTO {

    private Integer idProyecto;

    private Integer idPeriodoImputacion;

    private String nombreProyecto;

    private Integer idTipoActividad;

    private CtTiposActividad tipoActividad;

    private Integer idEstadoImputacion;

    private CtEstadosImputaciones estadoImputacion;

    private String observaciones;

    private Integer idCiaValidador;

    private ValidacionIAsPeriodosDTO periodoImputacion;

    public ValidacionIAsProyectosDTO(Integer idProyecto, Integer idPeriodoImputacion, String nombreProyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion, CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador, ValidacionIAsPeriodosDTO periodoImputacion) {
        this.idProyecto = idProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.nombreProyecto = nombreProyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.periodoImputacion = periodoImputacion;
    }

    public ValidacionIAsProyectosDTO(Integer idProyecto, Integer idPeriodoImputacion, String nombreProyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion, CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador) {
        this.idProyecto = idProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.nombreProyecto = nombreProyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
    }

    public ValidacionIAsProyectosDTO() {

    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

    public String getNombreProyecto() {
        return nombreProyecto;
    }

    public void setNombreProyecto(String nombreProyecto) {
        this.nombreProyecto = nombreProyecto;
    }

    public Integer getIdTipoActividad() {
        return idTipoActividad;
    }

    public void setIdTipoActividad(Integer idTipoActividad) {
        this.idTipoActividad = idTipoActividad;
    }

    public CtTiposActividad getTipoActividad() {
        return tipoActividad;
    }

    public void setTipoActividad(CtTiposActividad tipoActividad) {
        this.tipoActividad = tipoActividad;
    }

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public CtEstadosImputaciones getEstadoImputacion() {
        return estadoImputacion;
    }

    public void setEstadoImputacion(CtEstadosImputaciones estadoImputacion) {
        this.estadoImputacion = estadoImputacion;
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

    public ValidacionIAsPeriodosDTO getPeriodoImputacion() {
        return periodoImputacion;
    }

    public void setPeriodoImputacion(ValidacionIAsPeriodosDTO periodoImputacion) {
        this.periodoImputacion = periodoImputacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionIAsProyectosDTO that = (ValidacionIAsProyectosDTO) o;
        return Objects.equals(idProyecto, that.idProyecto) && Objects.equals(idPeriodoImputacion, that.idPeriodoImputacion) && Objects.equals(nombreProyecto, that.nombreProyecto) && Objects.equals(idTipoActividad, that.idTipoActividad) && Objects.equals(tipoActividad, that.tipoActividad) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion) && Objects.equals(estadoImputacion, that.estadoImputacion) && Objects.equals(observaciones, that.observaciones) && Objects.equals(idCiaValidador, that.idCiaValidador) && Objects.equals(periodoImputacion, that.periodoImputacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idProyecto, idPeriodoImputacion, nombreProyecto, idTipoActividad, tipoActividad, idEstadoImputacion, estadoImputacion, observaciones, idCiaValidador, periodoImputacion);
    }

    @Override
    public String toString() {
        return "ValidacionIAsProyectosDTO{" +
                "idProyecto=" + idProyecto +
                ", idPeriodoImputacion=" + idPeriodoImputacion +
                ", nombreProyecto='" + nombreProyecto + '\'' +
                ", idTipoActividad=" + idTipoActividad +
                ", tipoActividad=" + tipoActividad +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", estadoImputacion=" + estadoImputacion +
                ", observaciones='" + observaciones + '\'' +
                ", idCiaValidador=" + idCiaValidador +
                ", periodoImputacion=" + periodoImputacion +
                '}';
    }
}
