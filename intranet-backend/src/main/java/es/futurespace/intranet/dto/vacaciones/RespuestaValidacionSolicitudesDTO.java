package es.futurespace.intranet.dto.vacaciones;

import lombok.Data;

@Data
public class RespuestaValidacionSolicitudesDTO {

    private Integer idSolicitud;

    /**
     * Si esta a true significa que se ha validado y si está a false, se ha rechazado
     */
    private Boolean isValidada;

    private String comentario;
}
