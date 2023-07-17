package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.IasConstants;

public enum TipoEvento {
    IA_RECHAZADO(IasConstants.EVENTO_IA),
    MODIF_PROYECTO(IasConstants.EVENTO_IA2),
    IA_MODIFICADO(IasConstants.EVENTO_IA3);

    private final String nombre;

    TipoEvento(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
