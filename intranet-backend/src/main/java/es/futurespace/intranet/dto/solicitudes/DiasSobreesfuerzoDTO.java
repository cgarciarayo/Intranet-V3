package es.futurespace.intranet.dto.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.solicitudes.CtEstadosSolicitud;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;

@Data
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
}

