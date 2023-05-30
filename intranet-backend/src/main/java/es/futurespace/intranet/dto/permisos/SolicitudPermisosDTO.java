package es.futurespace.intranet.dto.permisos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtEstadoPermiso;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import lombok.Data;

@Data
public class SolicitudPermisosDTO {
    private Integer idTipoPermiso;

    private EmEmpleados empleado;
    private CtTipoPermiso permiso;
    private CtEstadoPermiso estado;
    private java.util.Date fechaInicio;
    private java.util.Date fechaFin;
    private java.util.Date fechaSolicitud;
    private Integer idCiaEmpleado;
    private Boolean justicantePendiente;
    private Boolean justificado;

    public SolicitudPermisosDTO(PmSolicitudPermiso solicitudPermiso,Boolean justificado,Boolean justicantePendiente){
        this.idTipoPermiso=solicitudPermiso.getIdTipoPermiso();
        this.permiso=solicitudPermiso.getPermiso();
        this.estado=solicitudPermiso.getEstado();
        this.fechaInicio=solicitudPermiso.getFechaInicio();
        this.fechaFin=solicitudPermiso.getFechaFin();
        this.fechaSolicitud=solicitudPermiso.getFechaSolicitud();
        this.idCiaEmpleado=solicitudPermiso.getIdCiaEmpleado();
        this.justificado=justificado;
        this.justicantePendiente=justicantePendiente;
    }

    public SolicitudPermisosDTO(PmSolicitudPermiso solicitudPermiso){
        this.idTipoPermiso=solicitudPermiso.getIdTipoPermiso();
        this.permiso=solicitudPermiso.getPermiso();
        this.estado=solicitudPermiso.getEstado();
        this.fechaInicio=solicitudPermiso.getFechaInicio();
        this.fechaFin=solicitudPermiso.getFechaFin();
        this.fechaSolicitud=solicitudPermiso.getFechaSolicitud();
        this.idCiaEmpleado=solicitudPermiso.getIdCiaEmpleado();
    }
    public SolicitudPermisosDTO() {
    }
}
