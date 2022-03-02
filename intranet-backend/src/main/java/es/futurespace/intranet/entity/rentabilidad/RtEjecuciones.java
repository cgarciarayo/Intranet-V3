package es.futurespace.intranet.entity.rentabilidad;


import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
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
    private Float valor;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @ManyToOne
    @JoinColumn(name="idCiaUsuarioAlta",
            referencedColumnName = "idCiaEmpleado",insertable = false,updatable = false)
    private EmEmpleados usuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    @ManyToOne
    @JoinColumn(name="idCiaUsuarioModi",
            referencedColumnName = "idCiaEmpleado",insertable = false,updatable = false)
    private EmEmpleados usuarioModi;

    /**Constructor por defecto**/
    public RtEjecuciones() {
    }
    /**Constructor con parámetros**/
    public RtEjecuciones(Integer idEjecucion, Integer idProyecto, PrProyectos proyecto,
                         Integer idTipoCalculoRentabilidad, CtTipoCalculoRentabilidad tipoCalculoRentabilidad,
                         java.sql.Date mes, Float valor, Date fechaAlta, Integer idCiaUsuarioAlta,
                         EmEmpleados usuarioAlta, Date fechaModi, Integer idCiaUsuarioModi, EmEmpleados usuarioModi) {
        this.idEjecucion = idEjecucion;
        this.idProyecto = idProyecto;
        this.proyecto = proyecto;
        this.idTipoCalculoRentabilidad = idTipoCalculoRentabilidad;
        this.tipoCalculoRentabilidad = tipoCalculoRentabilidad;
        this.mes = mes;
        this.valor = valor;
        this.fechaAlta = fechaAlta;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.usuarioAlta = usuarioAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.usuarioModi = usuarioModi;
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

    public Float getValor() {
        return valor;
    }

    public void setValor(Float valor) {
        this.valor = valor;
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

    public EmEmpleados getUsuarioAlta() {
        return usuarioAlta;
    }

    public void setUsuarioAlta(EmEmpleados usuarioAlta) {
        this.usuarioAlta = usuarioAlta;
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

    public EmEmpleados getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(EmEmpleados usuarioModi) {
        this.usuarioModi = usuarioModi;
    }
    /**Equals and hashCode**/
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RtEjecuciones that = (RtEjecuciones) o;
        return Objects.equals(idEjecucion, that.idEjecucion) && Objects.equals(idProyecto, that.idProyecto) && Objects.equals(proyecto, that.proyecto) && Objects.equals(idTipoCalculoRentabilidad, that.idTipoCalculoRentabilidad) && Objects.equals(tipoCalculoRentabilidad, that.tipoCalculoRentabilidad) && Objects.equals(mes, that.mes) && Objects.equals(valor, that.valor) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(usuarioAlta, that.usuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) && Objects.equals(usuarioModi, that.usuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEjecucion, idProyecto, proyecto, idTipoCalculoRentabilidad, tipoCalculoRentabilidad, mes, valor, fechaAlta, idCiaUsuarioAlta, usuarioAlta, fechaModi, idCiaUsuarioModi, usuarioModi);
    }

    /**toString**/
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
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", usuarioAlta=" + usuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", usuarioModi=" + usuarioModi +
                '}';
    }
}