package es.futurespace.intranet.dto.fichajes;

import lombok.Data;

import java.util.Date;

@Data
public class FichajesControlAccesoDTO {

    private Integer idUsuario;

    private Integer puerta;

    private boolean fichajeValido;

    private Date fechaHoraFichaje;

    private String tarjetaControlAcceso;
}
