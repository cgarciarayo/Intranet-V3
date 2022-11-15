package es.futurespace.intranet.dto.solicitudes;


import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.solicitudes.CtEstadosSolicitud;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Objects;


public class DiasSobreesfuerzoDTO implements Serializable {


    private Integer idSolicitudSE;
    
    private Integer idCiaEmpleado;
    
    private EmEmpleados empleado;
    
    private Integer idCiaSolicitor;
    
    private EmEmpleados emSolicitor;
    
    private Integer numeroDias;
    
    private String justificacion;
    
    private Integer idEstado;
    
    private CtEstadosSolicitud estadoSolicitud;
    
    private Timestamp fechaAlta;
    
    private Timestamp fechaModi;
    
    private Integer idCiaUsuarioModi;
    
    private EmEmpleados usuarioModi;
    private Object getEmSolicitor;


    public DiasSobreesfuerzoDTO(Integer idSolicitudSE, Integer idCiaEmpleado, EmEmpleados empleado, Integer idCiaSolicitor, EmEmpleados emSolicitor, Integer numeroDias, String justificacion, Integer idEstado, CtEstadosSolicitud estadoSolicitud, Timestamp fechaAlta, Timestamp fechaModi, Integer idCiaUsuarioModi, EmEmpleados usuarioModi) {
        this.idSolicitudSE = idSolicitudSE;
        this.idCiaEmpleado = idCiaEmpleado;
        this.empleado = empleado;
        this.idCiaSolicitor = idCiaSolicitor;
        this.emSolicitor = emSolicitor;
        this.numeroDias = numeroDias;
        this.justificacion = justificacion;
        this.idEstado = idEstado;
        this.estadoSolicitud = estadoSolicitud;
        this.fechaAlta = fechaAlta;
        this.fechaModi = fechaModi;
        this.idCiaUsuarioModi = idCiaUsuarioModi;
        this.usuarioModi = usuarioModi;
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

    public EmEmpleados getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmEmpleados empleado) {
        this.empleado = empleado;
    }

    public Integer getIdCiaSolicitor() {
        return idCiaSolicitor;
    }

    public void setIdCiaSolicitor(Integer idCiaSolicitor) {
        this.idCiaSolicitor = idCiaSolicitor;
    }

    public EmEmpleados getEmSolicitor() {
        return emSolicitor;
    }

    public void setEmSolicitor(EmEmpleados emSolicitor) {
        this.emSolicitor = emSolicitor;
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

    public EmEmpleados getUsuarioModi() {
        return usuarioModi;
    }

    public void setUsuarioModi(EmEmpleados usuarioModi) {
        this.usuarioModi = usuarioModi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DiasSobreesfuerzoDTO that = (DiasSobreesfuerzoDTO) o;
        return Objects.equals(idSolicitudSE, that.getIdSolicitudSE()) 
                && Objects.equals(idCiaEmpleado, that.getIdCiaEmpleado()) 
                && Objects.equals(empleado, that.getEmpleado()) 
                && Objects.equals(idCiaSolicitor, that.getIdCiaSolicitor()) 
                && Objects.equals(emSolicitor, that.getEmSolicitor) 
                && Objects.equals(numeroDias, that.numeroDias) 
                && Objects.equals(justificacion, that.justificacion) 
                && Objects.equals(idEstado, that.idEstado) 
                && Objects.equals(estadoSolicitud, that.estadoSolicitud) 
                && Objects.equals(fechaAlta, that.fechaAlta) 
                && Objects.equals(fechaModi, that.fechaModi) 
                && Objects.equals(idCiaUsuarioModi, that.idCiaUsuarioModi) 
                && Objects.equals(usuarioModi, that.usuarioModi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSolicitudSE, idCiaEmpleado, empleado, idCiaSolicitor, emSolicitor, numeroDias, justificacion, idEstado, estadoSolicitud, fechaAlta, fechaModi, idCiaUsuarioModi, usuarioModi);
    }

    @Override
    public String toString() {
        return "EmDiasSobreesfuerzo{" +
                "idSolicitudSE=" + idSolicitudSE +
                ", idCiaEmpleado=" + idCiaEmpleado +
                ", empleado=" + empleado +
                ", idCiaSolicitor=" + idCiaSolicitor +
                ", emSolicitor=" + emSolicitor +
                ", numeroDias=" + numeroDias +
                ", justificacion='" + justificacion + '\'' +
                ", idEstado=" + idEstado +
                ", estadoSolicitud=" + estadoSolicitud +
                ", fechaAlta=" + fechaAlta +
                ", fechaModi=" + fechaModi +
                ", idCiaUsuarioModi=" + idCiaUsuarioModi +
                ", usuarioModi=" + usuarioModi +
                '}';
    }
}

