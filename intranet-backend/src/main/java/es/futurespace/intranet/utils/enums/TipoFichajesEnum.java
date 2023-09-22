package es.futurespace.intranet.utils.enums;

import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoFichajesEnum {
    CONEXION(0, FichajesConstants.ESTADO_FICHAJE_CONEXION),
    DESCONEXION(1, FichajesConstants.ESTADO_FICHAJE_DESCONEXION),
    PAUSA(2, FichajesConstants.ESTADO_FICHAJE_PAUSA),
    DESCONEXION_FORZOSA(3,FichajesConstants.ESTADO_FICHAJE_DESCONEXION_FORZADA);

    private int idTipoFichaje;
    private String nombreTipoFichajes;

}