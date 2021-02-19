package es.futurespace.intranet.service.fichajes;

public enum TipoFichajesEnum {
    CONEXION(0, "Conexion"),
    DESCONEXION(1, "Desconexion"),
    PAUSA(2, "Pausa");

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
