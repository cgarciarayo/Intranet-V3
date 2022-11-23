package es.futurespace.intranet.service.mantenimiento.alarma;

public enum TipoEvento {
    IA_RECHAZADO("IA Rechazado"),
    MODIF_PROYECTO("Proyecto Modificado"),
    IA_MODIFICADO("IA Modificado");

    private final String nombre;

    TipoEvento(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
