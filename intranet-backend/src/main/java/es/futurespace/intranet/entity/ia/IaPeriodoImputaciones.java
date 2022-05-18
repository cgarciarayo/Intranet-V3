package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name = "IA_PERIODO_IMPUTACIONES")
public class IaPeriodoImputaciones implements Serializable {

    @Id
    @Column(name = "idPeriodoImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPeriodoImputacion;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @Column(name = "fechaInicio", nullable = false)
    private Date fechaInicio;

    @Column(name = "fechaFin", nullable = false)
    private Date fechaFin;

    @ManyToOne
    @JoinColumn(name = "idEstadoImputacion", referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadoImputacion;

    @Column(name = "idEstadoImputacion")
    private Integer idEstadoImputacion;

    @Column(name = "observaciones")
    private String observaciones;

    @ManyToOne
    @JoinColumn(name = "idCiaValidador", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados validador;

    @Column(name = "idCiaValidador")
    private Integer idCiaValidador;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    public IaPeriodoImputaciones() {
    }

    public IaPeriodoImputaciones(Integer idPeriodoImputacion, CtEstadosImputaciones estadoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.estadoImputacion = estadoImputacion;
    }

    public IaPeriodoImputaciones(Integer idPeriodoImputacion, EmEmpleados empleado, Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, CtEstadosImputaciones estadoImputacion, Integer idEstadoImputacion, String observaciones, Integer idCiaValidador, Integer idCiaUsuarioAlta, java.util.Date fechaAlta, Integer idCiaUsuarioModi, java.util.Date fechaModi) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.empleado = empleado;
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoImputacion = estadoImputacion;
        this.idEstadoImputacion = idEstadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.fechaModi = fechaModi;
    }

    public Integer getIdPeriodoImputacion() {
        return idPeriodoImputacion;
    }

    public void setIdPeriodoImputacion(Integer idPeriodoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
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

    public EmEmpleados getValidador() {
        return validador;
    }

    public void setValidador(EmEmpleados validador) {
        this.validador = validador;
    }

    public Integer getIdCiaValidador() {
        return idCiaValidador;
    }

    public void setIdCiaValidador(Integer idCiaValidador) {
        this.idCiaValidador = idCiaValidador;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public java.util.Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(java.util.Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public java.util.Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(java.util.Date fechaModi) {
        this.fechaModi = fechaModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaPeriodoImputaciones that = (IaPeriodoImputaciones) o;
        return Objects.equals(idPeriodoImputacion, that.idPeriodoImputacion)
                && Objects.equals(empleado, that.empleado)
                && Objects.equals(idCiaEmpleado, that.idCiaEmpleado)
                && Objects.equals(fechaInicio, that.fechaInicio)
                && Objects.equals(fechaFin, that.fechaFin)
                && Objects.equals(estadoImputacion, that.estadoImputacion)
                && Objects.equals(idEstadoImputacion, that.idEstadoImputacion)
                && Objects.equals(observaciones, that.observaciones)
                && Objects.equals(validador, that.validador)
                && Objects.equals(idCiaValidador, that.idCiaValidador)
                && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta)
                && Objects.equals(fechaAlta, that.fechaAlta)
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi)
                && Objects.equals(fechaModi, that.fechaModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPeriodoImputacion, empleado, idCiaEmpleado, fechaInicio, fechaFin, estadoImputacion,
                idEstadoImputacion, observaciones, validador, idCiaValidador, idCiaUsuarioAlta, fechaAlta,
                idCiaUsuarioModi, fechaModi);
    }

    @Override
    public String toString() {
        return "IaPeriodoImputaciones{" +
                "idPeriodoImputacion=" + idPeriodoImputacion +
                ", empleado=" + empleado +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", estadoImputacion=" + estadoImputacion +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", observaciones='" + observaciones + '\'' +
                ", validador=" + validador +
                ", idCiaValidador=" + idCiaValidador +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", fechaModi=" + fechaModi +
                '}';
    }
}
