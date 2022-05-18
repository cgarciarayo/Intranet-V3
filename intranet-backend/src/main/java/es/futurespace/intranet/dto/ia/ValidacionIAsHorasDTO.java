package es.futurespace.intranet.dto.ia;

import java.sql.Date;
import java.util.Objects;

public class ValidacionIAsHorasDTO {


    private Integer idImputacion;

    private Integer idImputacionProyecto;

    private ValidacionIAsProyectosDTO imputacionProyecto;

    private java.sql.Date fechaImputacion;

    private Float horasImputadas;

    public ValidacionIAsHorasDTO(Integer idImputacion, Integer idImputacionProyecto, ValidacionIAsProyectosDTO imputacionProyecto, Date fechaImputacion, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.idImputacionProyecto = idImputacionProyecto;
        this.imputacionProyecto = imputacionProyecto;
        this.fechaImputacion = fechaImputacion;
        this.horasImputadas = horasImputadas;
    }

    public ValidacionIAsHorasDTO(Integer idImputacion, Integer idImputacionProyecto, java.util.Date fechaImputacion, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.idImputacionProyecto = idImputacionProyecto;
        this.fechaImputacion = (Date) fechaImputacion;
        this.horasImputadas = horasImputadas;
    }

    public ValidacionIAsHorasDTO() {

    }

    public Integer getIdImputacion() {
        return idImputacion;
    }

    public void setIdImputacion(Integer idImputacion) {
        this.idImputacion = idImputacion;
    }

    public Integer getIdImputacionProyecto() {
        return idImputacionProyecto;
    }

    public void setIdImputacionProyecto(Integer idImputacionProyecto) {
        this.idImputacionProyecto = idImputacionProyecto;
    }

    public ValidacionIAsProyectosDTO getImputacionProyecto() {
        return imputacionProyecto;
    }

    public void setImputacionProyecto(ValidacionIAsProyectosDTO imputacionProyecto) {
        this.imputacionProyecto = imputacionProyecto;
    }

    public Date getFechaImputacion() {
        return fechaImputacion;
    }

    public void setFechaImputacion(Date fechaImputacion) {
        this.fechaImputacion = fechaImputacion;
    }

    public Float getHorasImputadas() {
        return horasImputadas;
    }

    public void setHorasImputadas(Float horasImputadas) {
        this.horasImputadas = horasImputadas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValidacionIAsHorasDTO that = (ValidacionIAsHorasDTO) o;
        return Objects.equals(idImputacion, that.idImputacion) && Objects.equals(idImputacionProyecto, that.idImputacionProyecto) && Objects.equals(imputacionProyecto, that.imputacionProyecto) && Objects.equals(fechaImputacion, that.fechaImputacion) && Objects.equals(horasImputadas, that.horasImputadas);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idImputacion, idImputacionProyecto, imputacionProyecto, fechaImputacion, horasImputadas);
    }

    @Override
    public String toString() {
        return "ValidacionIAsHorasDTO{" +
                "idImputacion=" + idImputacion +
                ", idImputacionProyecto=" + idImputacionProyecto +
                ", imputacionProyecto=" + imputacionProyecto +
                ", fechaImputacion=" + fechaImputacion +
                ", horasImputadas=" + horasImputadas +
                '}';
    }
}
