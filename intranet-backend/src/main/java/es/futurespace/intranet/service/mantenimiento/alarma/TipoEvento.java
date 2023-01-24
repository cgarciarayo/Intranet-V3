package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.utils.constants.Constants;

public enum TipoEvento {
    IA_RECHAZADO(Constants.EVENTO_IA),
    MODIF_PROYECTO(Constants.EVENTO_IA2),
    IA_MODIFICADO(Constants.EVENTO_IA3);

    private final String nombre;

    TipoEvento(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
