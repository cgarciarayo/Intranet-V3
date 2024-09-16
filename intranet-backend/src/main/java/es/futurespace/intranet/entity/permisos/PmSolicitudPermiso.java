package es.futurespace.intranet.entity.permisos;

import java.io.Serializable;
import java.util.Date;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "PM_SOLICITUD_PERMISOS")
@Data
public class PmSolicitudPermiso implements Serializable {
    @Id
    @Column(name="idSolicitudPermiso",length = 11,nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitudPermiso;

    @Column(name="idCiaEmpleado", length = 11, nullable = false)
    private Integer idCiaEmpleado;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "idCiaEmpleado", referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false)
    private EmEmpleados empleado;

    @Column(name = "idTipoPermiso", length = 11,nullable = false)
    private Integer idTipoPermiso;

    @Column(name = "idEstado",nullable = false)
    private Integer idEstado;

    @Column(name = "fechaInicio" ,nullable = false)
    private java.util.Date fechaInicio;

    @Column(name = "fechaFin",nullable = false)
    private java.util.Date fechaFin;

    @Column(name = "fechaSolicitud")
    private java.util.Date fechaSolicitud;

    @Column(name="motivo")
    private String motivo;

    @Column(name = "justificante",length = 300)
    private String justificante;

    @Column(name = "idCiaUsuarioAlta",nullable = false)
    private Integer idCiaUsuarioAlta;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="idTipoPermiso",nullable = false,referencedColumnName = "idTipoPermiso", insertable = false, updatable = false)
    private CtTipoPermiso permiso;

    @ManyToOne
    @JoinColumn(name ="idEstado",nullable = false,referencedColumnName = "idEstado", insertable = false, updatable = false )
    private CtEstadoPermiso estado;

    public PmSolicitudPermiso(Integer idSolicitudPermiso, Integer idCiaEmpleado, Integer idTipoPermiso, Integer idEstado, Date fechaInicio, Date fechaFin, String motivo, String justificante, CtTipoPermiso permiso, CtEstadoPermiso estado, Date fechaSolicitud, Integer idCiaUsuarioAlta) {
        this.idSolicitudPermiso = idSolicitudPermiso;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idTipoPermiso = idTipoPermiso;
        this.idEstado = idEstado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.motivo = motivo;
        this.fechaSolicitud = fechaSolicitud;
        this.justificante = justificante;
        this.idCiaUsuarioAlta = idCiaUsuarioAlta;
        this.permiso = permiso;
        this.estado = estado;
    }
    

    public PmSolicitudPermiso() {}
}
