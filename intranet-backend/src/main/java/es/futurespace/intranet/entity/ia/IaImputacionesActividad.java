package es.futurespace.intranet.entity.ia;

import es.futurespace.intranet.entity.estados_imputaciones.CtEstadosImputaciones;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.math.BigDecimal;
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
    @JoinColumn(name= "idCiaEmpleado", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    public Integer getIdImputacionActividad() {
        return idImputacionActividad;
    }

//    @ManyToOne
//    @JoinColumn(name= "idProyecto", nullable = false,
//            referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
//    private PrProyectos proyecto;

    @ManyToOne
    @JoinColumn(name= "idEstadoImputacion", nullable = false,
            referencedColumnName = "idEstadoImputacion", insertable = false, updatable = false)
    private CtEstadosImputaciones estadosImputaciones;


    public void setIdImputacionActividad(Integer idImputacionActividad) {
        this.idImputacionActividad = idImputacionActividad;
    }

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



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesActividad that = (IaImputacionesActividad) o;
        return Objects.equals(idImputacionActividad, that.idImputacionActividad)
                && Objects.equals(idCiaEmpleado, that.idCiaEmpleado)
                && Objects.equals(idProyecto, that.idProyecto)
                && Objects.equals(idTipoActividad, that.idTipoActividad)
                && Objects.equals(numeroHoras, that.numeroHoras)
                && Objects.equals(idEstadoImputacion, that.idEstadoImputacion)
                && Objects.equals(idCiaEmpleadoValidador, that.idCiaEmpleadoValidador)
                && Objects.equals(observaciones, that.observaciones)
                && Objects.equals(fechaAlta, that.fechaAlta)
                && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta)
                && Objects.equals(fechaModi, that.fechaModi)
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idImputacionActividad, idCiaEmpleado, idProyecto, idTipoActividad, numeroHoras,
                idEstadoImputacion, idCiaEmpleadoValidador, observaciones, fechaAlta, idCiaUsuarioAlta, fechaModi,
                idCiaUsuarioModi);
    }

    @Override
    public String toString() {
        return "IaImputacionesActividad{" +
                "idImputacionActividad=" + idImputacionActividad +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idProyecto=" + idProyecto +
                ", idTipoActividad=" + idTipoActividad +
                ", numeroHoras=" + numeroHoras +
                ", idEstadoImputacion=" + idEstadoImputacion +
                ", idCiaEmpleadoValidador=" + idCiaEmpleadoValidador +
                ", observaciones='" + observaciones + '\'' +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
