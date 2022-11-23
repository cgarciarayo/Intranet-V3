package es.futurespace.intranet.service.fichajes;

public enum ProcedenciaEnum {
    FICHAJE_ONLINE(0, "Fichaje Online"),
    MADRID(1, "Madrid"),
    CUENCA(2, "Cuenca"),
    CPD(3, "CPD"),
    ALMACEN(4, "Almacen");

    private final int idProcedencia;
    private final String nombreOficina;

    ProcedenciaEnum(int idProcedencia, String nombreOficina) {
        this.idProcedencia = idProcedencia;
        this.nombreOficina = nombreOficina;
    }

    public int getIdProcedencia() {
        return idProcedencia;
    }


    public String getNombreOficina() {
        return nombreOficina;
    }

}
