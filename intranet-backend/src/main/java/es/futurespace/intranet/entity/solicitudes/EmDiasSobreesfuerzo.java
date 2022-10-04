package es.futurespace.intranet.entity.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Objects;

@Entity
@Table(name = "EM_DIAS_SOBREESFUERZO")
public class EmDiasSobreesfuerzo implements Serializable {

    @Id
    @Column(name = "idSolicitudSE", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitudSE;

    @Column(name = "idCiaEmpleado", nullable = false)
    private Integer idCiaEmpleado;

    @ManyToOne
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idCiaSolicitor", nullable = false)
    private Integer idCiaSolicitor;

    @ManyToOne
    @JoinColumn(name = "idCiaSolicitor", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados emSolicitor;

    @Column(name = "numeroDias", nullable = false)
    private Integer numeroDias;

    @Column(name = "justificacion", nullable = false)
    private String justificacion;

    @Column(name = "idEstado", nullable = false)
    private Integer idEstado;

    @ManyToOne
    @JoinColumn(name = "idEstado", referencedColumnName = "idEstado", insertable = false, updatable = false)
    private CtEstadosSolicitud estadoSolicitud;

    @Column(name = "fechaAlta", nullable = false)
    private Timestamp fechaAlta;

    @Column(name = "fechaModi", nullable = false)
    private Timestamp fechaModi;

    @Column(name = "idCiaUsuarioModi", nullable = false)
    private Integer idCiaUsuarioModi;

    @ManyToOne
    @JoinColumn(name = "idCiaUsuarioModi", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados usuarioModi;

    public EmDiasSobreesfuerzo() {}

    public EmDiasSobreesfuerzo(Integer idSolicitudSE, Integer idCiaEmpleado, Integer idCiaSolicitor,
                               Integer numeroDias, String justificacion, Integer idEstado,
                               Timestamp fechaAlta, Timestamp fechaModi,
                               Integer idCiaUsuarioModi) {

        this.idSolicitudSE = idSolicitudSE;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idCiaSolicitor = idCiaSolicitor;
        this.numeroDias = numeroDias;
        this.justificacion = justificacion;
        this.idEstado = idEstado;
        this.fechaAlta = fechaAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
    }

    public Integer getIdSolicitudSE() {
        return idSolicitudSE;
    }

    public void setIdSolicitudSE(Integer idSolicitudSE) {
        this.idSolicitudSE = idSolicitudSE;
    }

    public Integer getIdCiaEmpleado() {
        return idCiaEmpleado;
    }

    public void setIdCiaEmpleado(Integer idCiaEmpleado) {
        this.idCiaEmpleado = idCiaEmpleado;
    }

    public Integer getIdCiaSolicitor() {
        return idCiaSolicitor;
    }

    public void setIdCiaSolicitor(Integer idCiaSolicitor) {
        this.idCiaSolicitor = idCiaSolicitor;
    }

    public Integer getNumeroDias() {
        return numeroDias;
    }

    public void setNumeroDias(Integer numeroDias) {
        this.numeroDias = numeroDias;
    }

    public String getJustificacion() {
        return justificacion;
    }

    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

    public Integer getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(Integer idEstado) {
        this.idEstado = idEstado;
    }

    public CtEstadosSolicitud getEstadoSolicitud() {
        return estadoSolicitud;
    }

    public void setEstadoSolicitud(CtEstadosSolicitud estadoSolicitud) {
        this.estadoSolicitud = estadoSolicitud;
    }

    public Timestamp getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(Timestamp fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public Timestamp getFechaModi() {
        return fechaModi;
    }

    public void setFechaModi(Timestamp fechaModi) {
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
        EmDiasSobreesfuerzo that = (EmDiasSobreesfuerzo) o;
        return Objects.equals(idSolicitudSE, that.idSolicitudSE)
                && Objects.equals(idCiaEmpleado, that.idCiaEmpleado)
                && Objects.equals(idCiaSolicitor, that.idCiaSolicitor)
                && Objects.equals(numeroDias, that.numeroDias)
                && Objects.equals(justificacion, that.justificacion)
                && Objects.equals(idEstado, that.idEstado)
                && Objects.equals(estadoSolicitud, that.estadoSolicitud)
                && Objects.equals(fechaAlta, that.fechaAlta)
                && Objects.equals(fechaModi, that.fechaModi)
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudSE, idCiaEmpleado, idCiaSolicitor, numeroDias, justificacion, idEstado,
                fechaAlta, fechaModi, idCiaUsuarioModi);
    }

    @Override
    public String toString() {
        return "EmDiasSobreesfuerzo{" +
                "idSolicitudSE=" + idSolicitudSE +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", idCiaSolicitor=" + idCiaSolicitor +
                ", numeroDias=" + numeroDias +
                ", justificacion='" + justificacion + '\'' +
                ", idEstado=" + idEstado +
                ", fechaAlta=" + fechaAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                '}';
    }

    public void setEmSolicitor(EmEmpleados emSolitor) {
        this.emSolicitor = emSolitor;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public EmEmpleados getEmSolicitor() {
        return emSolicitor;
    }
}
