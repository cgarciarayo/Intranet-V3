package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.utils.constants.Constants;

public enum TipoFichajesEnum {
    CONEXION(0, Constants.ESTADO_FICHAJE),
    DESCONEXION(1, Constants.ESTADO_FICHAJE2),
    PAUSA(2, Constants.ESTADO_FICHAJE3);

    private int idTipoFichaje;
    private String nombreTipoFichajes;

    TipoFichajesEnum(int idTipoFichaje, String nombreTipoFichajes) {
        this.idTipoFichaje = idTipoFichaje;
        this.nombreTipoFichajes = nombreTipoFichajes;
    }

    public int getIdTipoFichaje() {
        return idTipoFichaje;
    }

    public void setIdTipoFichaje(int idTipoFichaje) {
        this.idTipoFichaje = idTipoFichaje;
    }

    public String getNombreTipoFichajes() {
        return nombreTipoFichajes;
    }

    public void setNombreTipoFichajes(String nombreTipoFichajes) {
        this.nombreTipoFichajes = nombreTipoFichajes;
    }
}
