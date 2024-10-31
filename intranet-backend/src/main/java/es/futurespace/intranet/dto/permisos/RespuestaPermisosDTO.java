package es.futurespace.intranet.dto.permisos;

import lombok.Data;

@Data
public class RespuestaPermisosDTO {

    private Integer idSolicitud;

    private Boolean isValidada;

    private String comentario;

    private Boolean rechazoPermiso;
}
