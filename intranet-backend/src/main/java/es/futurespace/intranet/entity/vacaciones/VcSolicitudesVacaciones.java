package es.futurespace.intranet.entity.vacaciones;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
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

    @Column(name= "idCiaEmpleado")
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Type(type = "string")
    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name = "diasPasadoConsumidos")
    private Integer diasPasadoConsumidos;


    @Column(name = "diasPresenteConsumidos")
    private Integer diasPresenteConsumidos;

    @Column(name = "diasSobreEsfuerzoConsumidos")
    private Integer diasSobreEsfuerzoConsumidos;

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


    public VcSolicitudesVacaciones() {
    }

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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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

    public Integer getDiasSobreEsfuerzoConsumidos() {
        return diasSobreEsfuerzoConsumidos;
    }

    public void setDiasSobreEsfuerzoConsumidos(Integer diasSobreEsfuerzoConsumidos) {
        this.diasSobreEsfuerzoConsumidos = diasSobreEsfuerzoConsumidos;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VcSolicitudesVacaciones that = (VcSolicitudesVacaciones) o;
        return Objects.equals(getIdSolicitudVacaciones(), that.getIdSolicitudVacaciones()) && Objects.equals(getIdEstadoVacaciones(), that.getIdEstadoVacaciones()) && Objects.equals(getEstadoVacaciones(), that.getEstadoVacaciones()) && Objects.equals(getIdCiaEmpleado(), that.getIdCiaEmpleado()) && Objects.equals(getEmpleado(), that.getEmpleado()) && Objects.equals(getDescripcion(), that.getDescripcion()) && Objects.equals(getDiasPasadoConsumidos(), that.getDiasPasadoConsumidos()) && Objects.equals(getDiasPresenteConsumidos(), that.getDiasPresenteConsumidos()) && Objects.equals(getDiasSobreEsfuerzoConsumidos(), that.getDiasSobreEsfuerzoConsumidos()) && Objects.equals(getFechaAlta(), that.getFechaAlta()) && Objects.equals(getIdCiaUsuarioAlta(), that.getIdCiaUsuarioAlta()) && Objects.equals(getFechaModi(), that.getFechaModi()) && Objects.equals(getIdCiaUsuarioModi(), that.getIdCiaUsuarioModi());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getIdSolicitudVacaciones(), getIdEstadoVacaciones(), getEstadoVacaciones(), getIdCiaEmpleado(), getEmpleado(), getDescripcion(), getDiasPasadoConsumidos(), getDiasPresenteConsumidos(), getDiasSobreEsfuerzoConsumidos(), getFechaAlta(), getIdCiaUsuarioAlta(), getFechaModi(), getIdCiaUsuarioModi());
    }

    @Override
    public String toString() {
        return "VcSolicitudesVacaciones{" +
                "idSolicitudVacaciones=" + idSolicitudVacaciones +
                ", idEstadoVacaciones=" + idEstadoVacaciones +
                ", estadoVacaciones=" + estadoVacaciones +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", empleado=" + empleado +
                ", descripcion='" + descripcion + '\'' +
                ", diasPasadoConsumidos=" + diasPasadoConsumidos +
                ", diasPresenteConsumidos=" + diasPresenteConsumidos +
                ", diasSobreEsfuerzoConsumidos=" + diasSobreEsfuerzoConsumidos +
                ", fechaAlta=" + fechaAlta +
                ", idCiaUsuarioAlta=" + idCiaUsuarioAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }
}
