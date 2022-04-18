package es.futurespace.intranet.entity.ia;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "IA_IMPUTACIONES_HORAS")
public class IaImputacionesHoras implements Serializable {

    @Id
    @Column(name = "idImputacion", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImputacion;

    @ManyToOne
    @JoinColumn(name = "idImputacionProyecto", referencedColumnName = "idImputacionProyecto", insertable = false, updatable = false)
    private IaImputacionesProyectos imputacionProyecto;

    @Column(name = "idImputacionProyecto", nullable = false)
    private Integer idImputacionProyecto;

    @Column(name = "fechaImputacion", nullable = false)
    private java.sql.Date fechaImputacion;

    @Column(name = "horasImputadas", nullable = false)
    private Float horasImputadas;

    @Column(name = "fechaAlta", nullable = false)
    private java.util.Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    public Integer getIdImputacion() {
        return idImputacion;
    }

    public void setIdImputacion(Integer idImputacion) {
        this.idImputacion = idImputacion;
    }

    public IaImputacionesProyectos getImputacionProyecto() {
        return imputacionProyecto;
    }

    public void setImputacionProyecto(IaImputacionesProyectos imputacionProyecto) {
        this.imputacionProyecto = imputacionProyecto;
    }

    public Integer getIdImputacionProyecto() {
        return idImputacionProyecto;
    }


    public void setIdImputacionProyecto(Integer idImputacionProyecto) {
        this.idImputacionProyecto = idImputacionProyecto;
    }

    public java.sql.Date getFechaImputacion() {
        return fechaImputacion;
    }

    public void setFechaImputacion(java.sql.Date fechaImputacion) {
        this.fechaImputacion = fechaImputacion;
    }

    public Float getHorasImputadas() {
        return horasImputadas;
    }

    public void setHorasImputadas(Float horasImputadas) {
        this.horasImputadas = horasImputadas;
    }

    public Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Date fechaAlta) {
        this.fechaAlta = fechaAlta;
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

    public Integer getIdCiaUsuarioModi() {
        return idCiaUsuarioModi;
    }

    public void setIdCiaUsuarioModi(Integer idCiaUsuarioModi) {
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public IaImputacionesHoras() {
    }

    public IaImputacionesHoras(Integer idImputacion, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.horasImputadas = horasImputadas;
    }

    public IaImputacionesHoras(Integer idImputacion, Integer idImputacionProyecto, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.idImputacionProyecto = idImputacionProyecto;
        this.horasImputadas = horasImputadas;
    }


    public IaImputacionesHoras(Integer idImputacion, IaImputacionesProyectos imputacionProyecto, Integer idImputacionProyecto,
                   java.sql.Date fechaImputacion, Float horasImputadas, Integer idPeriodoImputacion) {
        this.idImputacion = idImputacion;
        this.imputacionProyecto = imputacionProyecto;
        this.idImputacionProyecto = idImputacionProyecto;
        this.fechaImputacion = fechaImputacion;
        this.horasImputadas = horasImputadas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IaImputacionesHoras that = (IaImputacionesHoras) o;
        return Objects.equals(idImputacion, that.idImputacion)
                && Objects.equals(imputacionProyecto, that.imputacionProyecto)
                && Objects.equals(idImputacionProyecto, that.idImputacionProyecto)
                && Objects.equals(fechaImputacion, that.fechaImputacion)
                && Objects.equals(horasImputadas, that.horasImputadas)
                && Objects.equals(fechaAlta, that.fechaAlta)
                && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta)
                && Objects.equals(fechaModi, that.fechaModi)
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idImputacion, imputacionProyecto, idImputacionProyecto, fechaImputacion, horasImputadas,
                fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
    }

    @Override
    public String toString() {
        return "IaImputacionesHoras{" +
                "idImputacion=" + idImputacion +
                ", imputacionProyecto=" + imputacionProyecto +
                ", idImputacionProyecto=" + idImputacionProyecto +
                ", fechaImputacion=" + fechaImputacion +
                ", horasImputadas=" + horasImputadas +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
