package es.futurespace.intranet.dto.permisos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtEstadoPermiso;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import lombok.Data;

@Data
public class SolicitudPermisosDTO {

    private Integer idSolicitudPermiso;
    private Integer idTipoPermiso;

    private String nombreEmpleado;
    private EmEmpleados empleado;
    private CtTipoPermiso permiso;
    private CtEstadoPermiso estado;
    private java.util.Date fechaInicio;
    private java.util.Date fechaFin;
    private java.util.Date fechaSolicitud;
    private String motivo;
    private Boolean cancelado;
    private Integer idCiaEmpleado;
    private Boolean justificantePendiente;
    private Boolean justificado;

    public SolicitudPermisosDTO(PmSolicitudPermiso solicitudPermiso,Boolean justificado,Boolean justificantePendiente,Boolean cancelado,
                                String motivo,String nombreEmpleado){
        this.idSolicitudPermiso=solicitudPermiso.getIdSolicitudPermiso();
        this.empleado=solicitudPermiso.getEmpleado();
        this.permiso=solicitudPermiso.getPermiso();
        this.estado=solicitudPermiso.getEstado();
        this.fechaInicio=solicitudPermiso.getFechaInicio();
        this.fechaFin=solicitudPermiso.getFechaFin();
        this.fechaSolicitud=solicitudPermiso.getFechaSolicitud();
        this.idCiaEmpleado=solicitudPermiso.getIdCiaEmpleado();
        this.motivo=solicitudPermiso.getMotivo();
        this.cancelado=cancelado;
        this.justificado=justificado;
        this.justificantePendiente=justificantePendiente;
        this.nombreEmpleado=nombreEmpleado;
    }

    public SolicitudPermisosDTO(PmSolicitudPermiso solicitudPermiso,String nombreEmpleado){
        this.idSolicitudPermiso=solicitudPermiso.getIdSolicitudPermiso();
        this.empleado=solicitudPermiso.getEmpleado();
        this.permiso=solicitudPermiso.getPermiso();
        this.estado=solicitudPermiso.getEstado();
        this.fechaInicio=solicitudPermiso.getFechaInicio();
        this.fechaFin=solicitudPermiso.getFechaFin();
        this.fechaSolicitud=solicitudPermiso.getFechaSolicitud();
        this.nombreEmpleado=nombreEmpleado;
    }
    public SolicitudPermisosDTO(PmSolicitudPermiso solicitudPermiso,Boolean justificado,String nombreEmpleado){
        this.idSolicitudPermiso=solicitudPermiso.getIdSolicitudPermiso();
        this.empleado=solicitudPermiso.getEmpleado();
        this.permiso=solicitudPermiso.getPermiso();
        this.estado=solicitudPermiso.getEstado();
        this.fechaInicio=solicitudPermiso.getFechaInicio();
        this.fechaFin=solicitudPermiso.getFechaFin();
        this.fechaSolicitud=solicitudPermiso.getFechaSolicitud();
        this.justificado=justificado;
        this.nombreEmpleado=nombreEmpleado;
    }
    public SolicitudPermisosDTO() {
    }
}
