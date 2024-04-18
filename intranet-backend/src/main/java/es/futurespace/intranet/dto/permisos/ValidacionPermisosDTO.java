package es.futurespace.intranet.dto.permisos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.permisos.CtEstadoPermiso;
import es.futurespace.intranet.entity.permisos.CtTipoPermiso;
import es.futurespace.intranet.entity.permisos.PmSolicitudPermiso;
import lombok.Data;

@Data
public class ValidacionPermisosDTO {

    private Integer idCiaEmpleado;
    private String nombreEmpleado;
    private String nombre;
    private java.util.Date fechaSolicitud;
    private java.util.Date fechaInicio;
    private java.util.Date fechaFin;
    private String estado;


    public ValidacionPermisosDTO(PmSolicitudPermiso solicitudPermiso, Integer idCiaEmpleado, String nombreEmpleado, String nombre, java.util.Date fechaSolicitud,
                                 java.util.Date fechaInicio, java.util.Date fechaFin, String estado){

        this.idCiaEmpleado=solicitudPermiso.getIdCiaEmpleado();
        this.nombreEmpleado=nombreEmpleado;
        this.nombre = nombre;
        this.fechaSolicitud = solicitudPermiso.getFechaSolicitud();
        this.fechaInicio = solicitudPermiso.getFechaInicio();
        this.fechaFin = solicitudPermiso.getFechaFin();
        this.estado = estado;
    }

    ValidacionPermisosDTO()
    {

    }
}
