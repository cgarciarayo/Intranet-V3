package es.futurespace.intranet.entity.permisos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "PM_SOLICITUD_PERMISOS")
@Data
public class PmSolicitudPermiso implements Serializable {
    @Id
    @Column(name="idSolicitudPermiso",length = 11,nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSolicitudPermiso;

    @Column(name="idCiaEmpleado",length = 11,nullable = false)
    private Integer idCiaEmpleado;
    @Column(name = "idTipoPermiso",length = 11,nullable = false)
    private Integer idTipoPermiso;
    @Column(name = "idEstado",nullable = false)
    private Integer idEstado;

    @Column(name = "fechaInicio" ,nullable = false)
    private java.util.Date fechaInicio;
    @Column(name = "fechaFin",nullable = false)
    private java.util.Date fechaFin;

    @Column(name="fechaBaja")
    private java.util.Date fechaBaja;

    @Column(name = "justificante",length = 30)
    private String justificante;
    @ManyToOne
    @JoinColumn(name="idTipoPermiso",nullable = false,referencedColumnName = "idTipoPermiso", insertable = false, updatable = false)
    private CtTipoPermiso permiso;

    @ManyToOne
    @JoinColumn(name ="idEstado",nullable = false,referencedColumnName = "idEstado", insertable = false, updatable = false )
    private CtEstadoPermiso estado;
    @ManyToOne
    @JoinColumn(name ="idCiaEmpleado",nullable = false,referencedColumnName = "idCiaEmpleado", insertable = false, updatable = false  )
    private EmEmpleados empleado;

    public PmSolicitudPermiso(Integer idSolicitudPermiso, Integer idCiaEmpleado, Integer idTipoPermiso, Integer idEstado, Date fechaInicio, Date fechaFin, Date fechaBaja, String justificante, CtTipoPermiso permiso, CtEstadoPermiso estado) {
        this.idSolicitudPermiso = idSolicitudPermiso;
        this.idCiaEmpleado = idCiaEmpleado;
        this.idTipoPermiso = idTipoPermiso;
        this.idEstado = idEstado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.fechaBaja = fechaBaja;
        this.justificante = justificante;
        this.permiso = permiso;
        this.estado = estado;
    }

    public PmSolicitudPermiso() {
    }
}
