package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.sql.Date;
import java.util.List;
import java.util.Objects;

public class IaImputacionesProyectosDTO {

    private Integer idImputacionProyecto;

    private PrProyectos proyecto;

    private CtTiposActividad actividad;

    private CtEstadosImputaciones estadoImputacion;

    private List<Float> horas;

    public IaImputacionesProyectosDTO() {
    }

    public IaImputacionesProyectosDTO(Integer idImputacionProyecto, PrProyectos proyecto, CtTiposActividad actividad, CtEstadosImputaciones estadoImputacion, List<Float> horas) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.proyecto = proyecto;
        this.actividad = actividad;
        this.estadoImputacion = estadoImputacion;
        this.horas = horas;
    }

    public Integer getIdImputacionProyecto() {
        return idImputacionProyecto;
    }

    public void setIdImputacionProyecto(Integer idImputacionProyecto) {
        this.idImputacionProyecto = idImputacionProyecto;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public CtTiposActividad getActividad() {
        return actividad;
    }

    public void setActividad(CtTiposActividad actividad) {
        this.actividad = actividad;
    }

    public CtEstadosImputaciones getEstadoImputacion() {
        return estadoImputacion;
    }

    public void setEstadoImputacion(CtEstadosImputaciones estadoImputacion) {
        this.estadoImputacion = estadoImputacion;
    }

    public List<Float> getHoras() {
        return this.horas;
    }

    public void setHoras(List<Float> horas) {
        this.horas = horas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesProyectosDTO that = (IaImputacionesProyectosDTO) o;
        return Objects.equals(getIdImputacionProyecto(), that.getIdImputacionProyecto()) && Objects.equals(getProyecto(), that.getProyecto()) && Objects.equals(getActividad(), that.getActividad()) && Objects.equals(getEstadoImputacion(), that.getEstadoImputacion()) && Objects.equals(getHoras(), that.getHoras());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdImputacionProyecto(), getProyecto(), getActividad(), getEstadoImputacion(), getHoras());
    }

    @Override
    public String toString() {
        return "IaImputacionesProyectosDTO{" +
                "idImputacionProyecto=" + idImputacionProyecto +
                ", proyecto=" + proyecto +
                ", actividad=" + actividad +
                ", estadoImputacion=" + estadoImputacion +
                ", horas=" + horas +
                '}';
    }
}
