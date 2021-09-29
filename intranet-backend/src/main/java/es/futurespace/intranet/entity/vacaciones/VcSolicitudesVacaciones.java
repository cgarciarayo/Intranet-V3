package es.futurespace.intranet.entity.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.util.Objects;

@Entity
@Table(name="VC_SOLICITUDES_VACACIONES")
public class VcSolicitudesVacaciones implements Serializable {

    @Id
    @Column(name = "idSolicitudVacaciones", nullable = false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer idSolicitudVacaciones;

    @Column(name = "idEstadoVacaciones")
    private Integer idEstadoVacaciones;

    @ManyToOne
    @JoinColumn(name = "idEstadoVacaciones",
            referencedColumnName = "idEstadoVacaciones", insertable = false, updatable = false)
    private CtEstadosVacaciones estadoVacaciones;

    @Type(type = "string")
    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name= "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado",
            referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "fechaInicio")
    private java.sql.Date fechaInicio;

    @Column(name = "fechaFin")
    private java.sql.Date fechaFin;

    @Column(name = "diasPasadoConsumidos")
    private Integer diasPasadoConsumidos;

    @Column(name = "diasPresenteConsumidos")
    private Integer diasPresenteConsumidos;

    @Column(name = "fechaAlta")
    private java.util.Date fechaAlta;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioAlta", nullable = false)
    private Integer idCiaUsuarioAlta;

    @Column(name = "fechaModi")
    private java.util.Date fechaModi;

    @Type(type = "integer")
    @Column(name = "idCiaUsuarioModi")
    private Integer idCiaUsuarioModi;

    public Integer getIdSolicitudVacaciones() {
        return idSolicitudVacaciones;
    }

    public void setIdSolicitudVacaciones(Integer idSolicitudVacaciones) {
        this.idSolicitudVacaciones = idSolicitudVacaciones;
    }

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }

    public void setIdEstadoVacaciones(Integer idEstadoVacaciones) {
        this.idEstadoVacaciones = idEstadoVacaciones;
    }

    public CtEstadosVacaciones getEstadoVacaciones() {
        return estadoVacaciones;
    }

    public void setEstadoVacaciones(CtEstadosVacaciones estadoVacaciones) {
        this.estadoVacaciones = estadoVacaciones;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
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

    public Integer getDiasPasadoConsumidos() {
        return diasPasadoConsumidos;
    }

    public void setDiasPasadoConsumidos(Integer diasPasadoConsumidos) {
        this.diasPasadoConsumidos = diasPasadoConsumidos;
    }

    public Integer getDiasPresenteConsumidos() {
        return diasPresenteConsumidos;
    }

    public void setDiasPresenteConsumidos(Integer diasPresenteConsumidos) {
        this.diasPresenteConsumidos = diasPresenteConsumidos;
    }

    public java.util.Date getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(java.util.Date fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Integer getIdCiaUsuarioAlta() {
        return idCiaUsuarioAlta;
    }

    public void setIdCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
    }

    public java.util.Date getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(java.util.Date fechaModi) {
        this.fechaModi = fechaModi;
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
        VcSolicitudesVacaciones that = (VcSolicitudesVacaciones) o;
        return Objects.equals(idSolicitudVacaciones, that.idSolicitudVacaciones) && Objects.equals(idEstadoVacaciones, that.idEstadoVacaciones) && Objects.equals(estadoVacaciones, that.estadoVacaciones) && Objects.equals(descripcion, that.descripcion) && Objects.equals(idCiaEmpleado, that.idCiaEmpleado) && Objects.equals(empleado, that.empleado) && Objects.equals(fechaInicio, that.fechaInicio) && Objects.equals(fechaFin, that.fechaFin) && Objects.equals(diasPasadoConsumidos, that.diasPasadoConsumidos) && Objects.equals(diasPresenteConsumidos, that.diasPresenteConsumidos) && Objects.equals(fechaAlta, that.fechaAlta) && Objects.equals(idCiaUsuarioAlta, that.idCiaUsuarioAlta) && Objects.equals(fechaModi, that.fechaModi) && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudVacaciones, idEstadoVacaciones, estadoVacaciones, descripcion, idCiaEmpleado, empleado, fechaInicio, fechaFin, diasPasadoConsumidos, diasPresenteConsumidos, fechaAlta, idCiaUsuarioAlta, fechaModi, idCiaUsuarioModi);
    }

    @Override
    public String toString() {
        return "VcSolicitudesVacaciones{" +
                "idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", idEstadoVacaciones=" + idEstadoVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                ", descripcion='" + descripcion + '\'' +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", empleado=" + empleado +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", diasPasadoConsumidos=" + diasPasadoConsumidos +
                ", diasPresenteConsumidos=" + diasPresenteConsumidos +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
