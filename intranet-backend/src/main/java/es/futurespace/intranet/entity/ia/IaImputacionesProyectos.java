package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "IA_IMPUTACIONES_PROYECTO")
public class IaImputacionesProyectos implements Serializable {

    @Id
    @Column(name = "idImputacionProyecto", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImputacionProyecto;


    @Column(name = "idPeriodoImputacion", nullable = false)
    private Integer idPeriodoImputacion;

    @ManyToOne
    @JoinColumn(name = "idPeriodoImputacion", referencedColumnName = "idPeriodoImputacion", insertable = false, updatable = false)
    private IaPeriodoImputaciones periodoImputacion;

    @Column(name = "idProyecto", nullable = false)
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name = "idProyecto", referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idTipoActividad", nullable = false)
    private Integer idTipoActividad;

    @ManyToOne
    @JoinColumn(name = "idTipoActividad", referencedColumnName = "idTipoActividad", insertable = false, updatable = false)
    private CtTiposActividad tipoActividad;

    @Column(name = "idEstadoImputacion", nullable = false)
    private Integer idEstadoImputacion;

    @ManyToOne
    @JoinColumn(name = "idEstadoImputacion", referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadoImputacion;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "idCiaValidador")
    private Integer idCiaValidador;

    @ManyToOne
    @JoinColumn(name = "idCiaValidador", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados validador;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;


    /**
     * contructor por defecto
     **/
    public IaImputacionesProyectos() {

    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, PrProyectos proyecto, CtTiposActividad tipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.proyecto = proyecto;
        this.tipoActividad = tipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idProyecto, Integer idTipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idProyecto = idProyecto;
        this.idTipoActividad = idTipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idProyecto, CtTiposActividad tipoActividad, CtEstadosImputaciones estadoImputacion) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idProyecto = idProyecto;
        this.tipoActividad = tipoActividad;
        this.estadoImputacion = estadoImputacion;
    }

    /**
     * contructor con parametros
     **/
    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idPeriodoImputacion, IaPeriodoImputaciones periodoImputacion, Integer idProyecto, PrProyectos proyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion, CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador, EmEmpleados validador, Integer idCiaUsuarioAlta, Date fechaAlta, Integer idCiaUsuarioModi, Date fechaModi) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.periodoImputacion = periodoImputacion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.validador = validador;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaModi = fechaModi;
    }

    public IaImputacionesProyectos(Integer idImputacionProyecto, Integer idPeriodoImputacion, IaPeriodoImputaciones periodoImputacion,
       Integer idProyecto, PrProyectos proyecto, Integer idTipoActividad, CtTiposActividad tipoActividad, Integer idEstadoImputacion,
       CtEstadosImputaciones estadoImputacion, String observaciones, Integer idCiaValidador) {
        this.idImputacionProyecto = idImputacionProyecto;
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.periodoImputacion = periodoImputacion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoActividad = idTipoActividad;
        this.tipoActividad = tipoActividad;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
    }

    /**
     * getters and Setters
     **/
    public Integer getIdImputacionProyecto() {
        return idImputacionProyecto;
    }

    public void setIdImputacionProyecto(Integer idImputacionProyecto) {
        this.idImputacionProyecto = idImputacionProyecto;
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

    public IaPeriodoImputaciones getPeriodoImputacion() {
        return periodoImputacion;
    }

    public void setPeriodoImputacion(IaPeriodoImputaciones periodoImputacion) {
        this.periodoImputacion = periodoImputacion;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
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

    public EmEmpleados getValidador() {
        return validador;
    }

    public void setValidador(EmEmpleados validador) {
        this.validador = validador;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    /**
     * equals and hashCode
     **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesProyectos that = (IaImputacionesProyectos) o;
        return Objects.equals(idImputacionProyecto, that.idImputacionProyecto) && Objects.equals(idPeriodoImputacion, that.idPeriodoImputacion) && Objects.equals(periodoImputacion, that.periodoImputacion) && Objects.equals(idProyecto, that.idProyecto) && Objects.equals(proyecto, that.proyecto) && Objects.equals(idTipoActividad, that.idTipoActividad) && Objects.equals(tipoActividad, that.tipoActividad) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion) && Objects.equals(estadoImputacion, that.estadoImputacion) && Objects.equals(observaciones, that.observaciones) && Objects.equals(idCiaValidador, that.idCiaValidador) && Objects.equals(validador, that.validador) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(fechaModi, that.fechaModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idImputacionProyecto, idPeriodoImputacion, periodoImputacion, idProyecto, proyecto, idTipoActividad, tipoActividad, idEstadoImputacion, estadoImputacion, observaciones, idCiaValidador, validador, idCiaUsuarioAlta, fechaAlta, idCiaUsuarioModi, fechaModi);
    }

    /**
     * toString
     **/
    @Override
    public String toString() {
        return "IaImputacionesProyectos{" +
                "idImputacionProyecto=" + idImputacionProyecto +
                ", idPeriodoImputacion=" + idPeriodoImputacion +
                ", periodoImputacion=" + periodoImputacion +
                ", idProyecto=" + idProyecto +
                ", proyecto=" + proyecto +
                ", idTipoActividad=" + idTipoActividad +
                ", tipoActividad=" + tipoActividad +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", estadoImputacion=" + estadoImputacion +
                ", observaciones='" + observaciones + '\'' +
                ", idCiaValidador=" + idCiaValidador +
                ", validador=" + validador +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaModi=" + fechaModi +
                '}';
    }
}