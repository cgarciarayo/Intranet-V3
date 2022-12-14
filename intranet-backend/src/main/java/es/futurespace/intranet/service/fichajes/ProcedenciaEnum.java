package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.utils.constants.Constants;

public enum ProcedenciaEnum {
    FICHAJE_ONLINE(0, Constants.CONTROL_PROCEDENCIA),
    MADRID(1, Constants.CONTROL_LOCALIZACION2),
    CUENCA(2, Constants.CONTROL_LOCALIZACION),
    CPD(3, Constants.CONTROL_PROCEDENCIA2),
    ALMACEN(4, Constants.CONTROL_PROCEDENCIA3);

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
