package es.futurespace.intranet.service.fichajes;

public enum ProcedenciaEnum {
    FICHAJE_ONLINE(0, "Fichaje Online"),
    MADRID(1, "Madrid"),
    CUENCA(2, "Cuenca");

    private int idProcedencia;
    private String nombreOficina;
    ProcedenciaEnum(int idProcedencia, String nombreOficina) {
        this.idProcedencia = idProcedencia;
        this.nombreOficina = nombreOficina;
    }

    public int getIdProcedencia() {
        return idProcedencia;
    }

    public void setIdProcedencia(int idProcedencia) {
        this.idProcedencia = idProcedencia;
    }

    public String getNombreOficina() {
        return nombreOficina;
    }

    public void setNombreOficina(String nombreOficina) {
        this.nombreOficina = nombreOficina;
    }
}
