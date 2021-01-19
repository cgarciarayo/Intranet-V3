package es.futurespace.intranet.entity.rentabilidad;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Proyecto;

import javax.persistence.*;
import java.math.BigDecimal;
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

    @Column(name = "idTipoCalculoRentabilidad")
    private Integer idTipoCalculoRentabilidad;

    @Column(name = "mes")
    private java.sql.Date mes;

    @Column(name = "valor", scale = 9,precision = 2)
    private BigDecimal valor;

    @Column(name = "fechaAlta")
    private Date fechaAlta;

    @Column(name = "idCiaUsuarioAlta")
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private Date fechaModi;

    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;


    @ManyToOne
    @JoinColumn(name = "idProyecto", nullable = false,
            referencedColumnName = "ID_PROYECTO",insertable = false, updatable = false)
    private Proyecto proyecto;

    @ManyToOne
    @JoinColumn(name= "idCiaUsuarioAlta", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoAlt;

    @ManyToOne
    @JoinColumn(name= "idCiaUsuarioModi", nullable = false,
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleadoMod;


//    public RtEjecuciones(){}


//    public RtEjecuciones(RtEjecucionesPk rtEjecucionesPk, BigDecimal valor,
//                         Integer idCiaUsuarioAlta, Integer idCiaUsuarioModi){
//
//        this.rtEjecucionesPk= rtEjecucionesPk;
//        this.valor = valor;
//        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
//        this.idCiaUsuarioModi = idCiaUsuarioModi;
//    }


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

    public Integer getIdTipoCalculoRentabilidad() {
        return idTipoCalculoRentabilidad;
    }

    public void setIdTipoCalculoRentabilidad(Integer idTipoCalculoRentabilidad) {
        this.idTipoCalculoRentabilidad = idTipoCalculoRentabilidad;
    }

    public java.sql.Date getMes() {
        return mes;
    }

    public void setMes(java.sql.Date mes) {
        this.mes = mes;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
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

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public EmEmpleados getEmpleadoAlt() {
        return empleadoAlt;
    }

    public void setEmpleadoAlt(EmEmpleados empleadoAlt) {
        this.empleadoAlt = empleadoAlt;
    }

    public EmEmpleados getEmpleadoMod() {
        return empleadoMod;
    }

    public void setEmpleadoMod(EmEmpleados empleadoMod) {
        this.empleadoMod = empleadoMod;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RtEjecuciones that = (RtEjecuciones) o;
        return Objects.equals(idEjecucion, that.idEjecucion) &&
                Objects.equals(idProyecto, that.idProyecto) &&
                Objects.equals(idTipoCalculoRentabilidad, that.idTipoCalculoRentabilidad) &&
                Objects.equals(mes, that.mes) &&
                Objects.equals(valor, that.valor) &&
                Objects.equals(fechaAlta, that.fechaAlta) &&
                Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) &&
                Objects.equals(fechaModi, that.fechaModi) &&
                Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) &&
                Objects.equals(proyecto, that.proyecto) &&
                Objects.equals(empleadoAlt, that.empleadoAlt) &&
                Objects.equals(empleadoMod, that.empleadoMod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEjecucion, idProyecto, idTipoCalculoRentabilidad, mes, valor, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi, proyecto, empleadoAlt, empleadoMod);
    }

    @Override
    public String toString() {
        return "RtEjecuciones{" +
                "idEjecucion=" + idEjecucion +
                ", idProyecto=" + idProyecto +
                ", idTipoCalculoRentabilidad=" + idTipoCalculoRentabilidad +
                ", mes=" + mes +
                ", valor=" + valor +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", proyecto=" + proyecto +
                ", empleadoAlt=" + empleadoAlt +
                ", empleadoMod=" + empleadoMod +
                '}';
    }
}