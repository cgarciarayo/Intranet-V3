package es.futurespace.intranet.entity.rentabilidad;


import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;


@Entity
@Table(name="RT_EJECUCIONES")

public class RtEjecuciones {

    @Id
    @Column(name = "idEjecucion")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idEjecucion;

    @Column(name = "idProyecto")
    private Integer idProyecto;

    @OneToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "idProyecto",insertable = false, updatable = false)
    private PrProyectos proyecto;

    @Column(name = "idTipoCalculoRentabilidad")
    private Integer idTipoCalculoRentabilidad;

    @ManyToOne
    @JoinColumn(name="idTipoCalculoRentabilidad",
            referencedColumnName = "idTipoCalculoRentabilidad",insertable = false,updatable = false)
    private CtTipoCalculoRentabilidad tipoCalculoRentabilidad;

    @Column(name = "mes")
    private java.sql.Date mes;

    @Column(name = "valor", scale = 9,precision = 2)
    private Double valor;

    @Column(name = "esEditable", nullable = false)
    private boolean isEditable;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    /**Constructor por defecto**/
    public RtEjecuciones() {
    }
    /**Constructor con parámetros**/
    public RtEjecuciones(Integer idEjecucion, Integer idProyecto, PrProyectos proyecto,
                         Integer idTipoCalculoRentabilidad, CtTipoCalculoRentabilidad tipoCalculoRentabilidad,
                         java.sql.Date mes, Double valor, Date fechaAlta, Integer idCiaUsuarioAlta,
                         Date fechaModi, Integer idCiaUsuarioModi) {
        this.idEjecucion = idEjecucion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoCalculoRentabilidad = idTipoCalculoRentabilidad;
        this.tipoCalculoRentabilidad = tipoCalculoRentabilidad;
        this.mes = mes;
        this.valor = valor;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    /**Getters and Setters**/

    public Integer getIdEjecucion() {
        return idEjecucion;
    }

    public void setIdEjecucion(Integer idEjecucion) {
        this.idEjecucion = idEjecucion;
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

    public Integer getIdTipoCalculoRentabilidad() {
        return idTipoCalculoRentabilidad;
    }

    public void setIdTipoCalculoRentabilidad(Integer idTipoCalculoRentabilidad) {
        this.idTipoCalculoRentabilidad = idTipoCalculoRentabilidad;
    }

    public CtTipoCalculoRentabilidad getTipoCalculoRentabilidad() {
        return tipoCalculoRentabilidad;
    }

    public void setTipoCalculoRentabilidad(CtTipoCalculoRentabilidad tipoCalculoRentabilidad) {
        this.tipoCalculoRentabilidad = tipoCalculoRentabilidad;
    }


    public java.sql.Date getMes() {
        return mes;
    }

    public void setMes(java.sql.Date mes) {
        this.mes = mes;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public boolean isEditable() {
        return isEditable;
    }

    public void setEditable(boolean editable) {
        isEditable = editable;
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


    /**Equals and hashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RtEjecuciones that = (RtEjecuciones) o;
        return isEditable() == that.isEditable() && Objects.equals(getIdEjecucion(), that.getIdEjecucion()) && Objects.equals(getIdProyecto(), that.getIdProyecto()) && Objects.equals(getProyecto(), that.getProyecto()) && Objects.equals(getIdTipoCalculoRentabilidad(), that.getIdTipoCalculoRentabilidad()) && Objects.equals(getTipoCalculoRentabilidad(), that.getTipoCalculoRentabilidad()) && Objects.equals(getMes(), that.getMes()) && Objects.equals(getValor(), that.getValor()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdEjecucion(), getIdProyecto(), getProyecto(), getIdTipoCalculoRentabilidad(), getTipoCalculoRentabilidad(), getMes(), getValor(), isEditable(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
    }

    @Override
    public String toString() {
        return "RtEjecuciones{" +
                "idEjecucion=" + idEjecucion +
                ", idProyecto=" + idProyecto +
                ", proyecto=" + proyecto +
                ", idTipoCalculoRentabilidad=" + idTipoCalculoRentabilidad +
                ", tipoCalculoRentabilidad=" + tipoCalculoRentabilidad +
                ", mes=" + mes +
                ", valor=" + valor +
                ", isEditable=" + isEditable +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}