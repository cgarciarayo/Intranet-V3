package es.futurespace.intranet.utils.enums;

import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoFichajesEnum {
    CONEXION(0, FichajesConstants.ESTADO_FICHAJE),
    DESCONEXION(1, FichajesConstants.ESTADO_FICHAJE2),
    PAUSA(2, FichajesConstants.ESTADO_FICHAJE3),
    DESCONEXION_FORZOSA(3,FichajesConstants.ESTADO_FICHAJE4);

    private int idTipoFichaje;
    private String nombreTipoFichajes;

}