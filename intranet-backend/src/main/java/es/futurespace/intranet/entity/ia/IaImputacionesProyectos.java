package es.futurespace.intranet.entity.ia;


import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "IA_IMPUTACIONES_PROYECTO")
public class IaImputacionesProyectos {

    @Id
    @Column(name = "idImputacionProyecto", nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idImputacionProyecto;

    @ManyToOne
    @JoinColumn(name="idPeriodoImputacion",
            referencedColumnName = "idPeriodoImputacion",insertable = false,updatable = false)
    private IaPeriodoImputaciones periodoImputacion;

    @Column(name = "idPeriodoImputacion")
    private Integer idPeriodoImputacion;

    @ManyToOne
    @JoinColumn(name="idProyecto",
            referencedColumnName = "idProyecto",insertable = false,updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @ManyToOne
    @JoinColumn(name= "idTipoActividad", nullable = false,
            referencedColumnName = "idTipoActividad", insertable = false, updatable = false)
    private CtTiposActividad actividad;

    @Column(name = "idTipoActividad")
    private Integer idTipoActividad;

    @ManyToOne
    @JoinColumn(name= "idEstadoImputacion", nullable = false,
            referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadoImputacion;

    @Column(name = "idEstadoImputacion")
    private Integer idEstadoImputacion;

    @Column(name = "observaciones", length = 250)
    private String observaciones;

    @Column(name = "idCiaValidador")
    private Integer idCiaValidador;

    @Column(name = "fechaAlta", nullable = false)
    private Date fechaAlta;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioAlta", referencedColumnName = "idCiaEmpleado", insertable = false,updatable = false)
    private EmEmpleados usuarioAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false,updatable = false)
    private EmEmpleados usuarioModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    /** constructor por defecto **/
    public IaImputacionesProyectos(){

    }
    /** getters and setters **/
    public Integer getIdImputacionProyecto() {
        return idImputacionProyecto;
    }

    public void setIdImputacionProyecto(Integer idImputacionProyecto) {
        this.idImputacionProyecto = idImputacionProyecto;
    }

    public IaPeriodoImputaciones getPeriodoImputacion() {
        return periodoImputacion;
    }

    public void setPeriodoImputacion(IaPeriodoImputaciones periodoImputacion) {
        this.periodoImputacion = periodoImputacion;
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

    public PrProyectos getProyecto() {
        return proyecto;
    }

    public void setProyecto(PrProyectos proyecto) {
        this.proyecto = proyecto;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public CtTiposActividad getActividad() {
        return actividad;
    }

    public void setActividad(CtTiposActividad actividad) {
        this.actividad = actividad;
    }

    public Integer getIdTipoActividad() {
        return idTipoActividad;
    }

    public void setIdTipoActividad(Integer idTipoActividad) {
        this.idTipoActividad = idTipoActividad;
    }

    public CtEstadosImputaciones getEstadoImputacion() {
        return estadoImputacion;
    }

    public void setEstadoImputacion(CtEstadosImputaciones estadoImputacion) {
        this.estadoImputacion = estadoImputacion;
    }

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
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

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public EmEmpleados getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(EmEmpleados usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    public EmEmpleados getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(EmEmpleados usuarioModi) {
        this.usuarioModi = usuarioModi;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }
    /** equals and hashcode **/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesProyectos that = (IaImputacionesProyectos) o;
        return Objects.equals(idImputacionProyecto, that.idImputacionProyecto) && Objects.equals(periodoImputacion, that.periodoImputacion) && Objects.equals(idPeriodoImputacion, that.idPeriodoImputacion) && Objects.equals(proyecto, that.proyecto) && Objects.equals(idProyecto, that.idProyecto) && Objects.equals(actividad, that.actividad) && Objects.equals(idTipoActividad, that.idTipoActividad) && Objects.equals(estadoImputacion, that.estadoImputacion) && Objects.equals(idEstadoImputacion, that.idEstadoImputacion) && Objects.equals(observaciones, that.observaciones) && Objects.equals(idCiaValidador, that.idCiaValidador) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(usuarioAlta, that.usuarioAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(usuarioModi, that.usuarioModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idImputacionProyecto, periodoImputacion, idPeriodoImputacion, proyecto, idProyecto, actividad, idTipoActividad, estadoImputacion, idEstadoImputacion, observaciones, idCiaValidador, fechaAlta, usuarioAlta, idCiaUsuarioAlta, fechaModi, usuarioModi, idCiaUsuarioModi);
    }
}
