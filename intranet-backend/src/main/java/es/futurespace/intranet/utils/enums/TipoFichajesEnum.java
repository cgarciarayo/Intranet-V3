package es.futurespace.intranet.utils.enums;

import es.futurespace.intranet.utils.constants.Constants;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoFichajesEnum {
    CONEXION(0, Constants.ESTADO_FICHAJE),
    DESCONEXION(1, Constants.ESTADO_FICHAJE2),
    PAUSA(2, Constants.ESTADO_FICHAJE3),
    DESCONEXION_FORZOSA(3,Constants.ESTADO_FICHAJE4);

    private int idTipoFichaje;
    private String nombreTipoFichajes;

}