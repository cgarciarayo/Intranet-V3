package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.estados_imputaciones.CtEstadosImputaciones;
import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "IA_IMPUTACIONES_ACTIVIDAD")
public class IaImputacionesActividad {

    @Id
    @Column(name = "idImputacionActividad", nullable = false)
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer idImputacionActividad;

    @Column(name = "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @Column(name = "idTipoActividad")
    private Integer idTipoActividad;

    @Column(name = "fechaActividad")
    private Date fechaActividad;

    @Column(name = "numeroHoras")
    private BigDecimal numeroHoras;

    @Column(name = "idEstadoImputacion")
    private Integer idEstadoImputacion;

    @Column(name = "idCiaEmpleadoValidador")
    private Integer idCiaEmpleadoValidador;

    @Column(name = "observaciones")
    private String observaciones;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @ManyToOne
    @JoinColumn(name= "idTipoActividad", nullable = false,
            referencedColumnName = "idTipoActividad", insertable = false, updatable = false)
    private CtTiposActividad actividad;

    @ManyToOne
    @JoinColumn(name= "idCiaEmpleado", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @ManyToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto", insertable = false, updatable = false)
    private PrProyectos proyecto;

    @ManyToOne
    @JoinColumn(name= "idEstadoImputacion", nullable = false,
            referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadosImputaciones;

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public Integer getIdTipoActividad() {
        return idTipoActividad;
    }

    public void setIdTipoActividad(Integer idTipoActividad) {
        this.idTipoActividad = idTipoActividad;
    }

    public Date getFechaActividad() {
        return fechaActividad;
    }

    public void setFechaActividad(Date fechaActividad) {
        this.fechaActividad = fechaActividad;
    }

    public BigDecimal getNumeroHoras() {
        return numeroHoras;
    }

    public void setNumeroHoras(BigDecimal numeroHoras) {
        this.numeroHoras = numeroHoras;
    }

    public Integer getIdEstadoImputacion() {
        return idEstadoImputacion;
    }

    public void setIdEstadoImputacion(Integer idEstadoImputacion) {
        this.idEstadoImputacion = idEstadoImputacion;
    }

    public Integer getIdCiaEmpleadoValidador() {
        return idCiaEmpleadoValidador;
    }

    public void setIdCiaEmpleadoValidador(Integer idCiaEmpleadoValidador) {
        this.idCiaEmpleadoValidador = idCiaEmpleadoValidador;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public CtTiposActividad getActividad() {
        return actividad;
    }

    public EmEmpleados getEmpleado() {
        if(empleado != null){
            return EmEmpleados.getEmpleadoLimited(empleado);
        }else {
            return null;
        }
    }

    public PrProyectos getProyecto() {
        if (proyecto !=null){
            return PrProyectos.getProjectLimited(proyecto);
        } else {
            return null;
        }
    }

    public CtEstadosImputaciones getEstadosImputaciones() {
        return estadosImputaciones;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesActividad that = (IaImputacionesActividad) o;
        return Objects.equals(idImputacionActividad, that.idImputacionActividad)
                && Objects.equals(idCiaEmpleado, that.idCiaEmpleado)
                && Objects.equals(idProyecto, that.idProyecto)
                && Objects.equals(idTipoActividad, that.idTipoActividad)
                && Objects.equals(fechaActividad, that.fechaActividad)
                && Objects.equals(numeroHoras, that.numeroHoras)
                && Objects.equals(idEstadoImputacion, that.idEstadoImputacion)
                && Objects.equals(idCiaEmpleadoValidador, that.idCiaEmpleadoValidador)
                && Objects.equals(observaciones, that.observaciones)
                && Objects.equals(fechaAlta, that.fechaAlta)
                && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta)
                && Objects.equals(fechaModi, that.fechaModi)
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi)
                && Objects.equals(actividad, that.actividad)
                && Objects.equals(empleado, that.empleado)
                && Objects.equals(proyecto, that.proyecto)
                && Objects.equals(estadosImputaciones, that.estadosImputaciones);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idImputacionActividad, idCiaEmpleado, idProyecto, idTipoActividad, fechaActividad,
                numeroHoras, idEstadoImputacion, idCiaEmpleadoValidador, observaciones, fechaAlta, idCiaUsuarioAlta,
                fechaModi, idCiaUsuarioModi, actividad, empleado, proyecto, estadosImputaciones);
    }

    @Override
    public String toString() {
        return "IaImputacionesActividad{" +
                "idImputacionActividad=" + idImputacionActividad +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idProyecto=" + idProyecto +
                ", idTipoActividad=" + idTipoActividad +
                ", fechaActividad=" + fechaActividad +
                ", numeroHoras=" + numeroHoras +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", idCiaEmpleadoValidador=" + idCiaEmpleadoValidador +
                ", observaciones='" + observaciones + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", actividad=" + actividad +
                ", empleado=" + empleado +
                ", proyecto=" + proyecto +
                ", estadosImputaciones=" + estadosImputaciones +
                '}';
    }
}
