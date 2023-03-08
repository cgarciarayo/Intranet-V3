package es.futurespace.intranet.utils.enums;

/**
 * Correspondencia con los tipos de calculo de la tabla PR_TIPOS_CALCULO_RENTABILIDAD
 */
public enum RentabilidadEnum {

    /*Grado de avance*/
    GRADO_AVANCE(1),
    /*Distribución de ingresos*/
    DISTRIBUCION_INGRESOS(2),
    /*Horas total*/
    HORAS_TOTAL(3),
    /*Horas otros*/
    HORAS_OTROS(4),
    /*Horas PL*/
    HORAS_PL(5),
    /*Horas Designer*/
    HORAS_DESIGNER(6),
    /*Horas Developer*/
    HORAS_DEVELOPER(7),
    /*Otros costes*/
    OTROS_COSTES(8),
    /*Coste total*/
    COSTES_TOTAL(9),
    /*Margen bruto*/
    MARGEN_BRUTO(10),
    /*% Rentabilidad*/
    PORC_RENTABILIDAD(11),
    /*Distribución de ingresos inicial*/
    DISTRIBUCION_INICIAL(12),
    /*Horas Becario*/
    HORAS_BECARIO(13),
    /*Horas Analista de Inteligencia*/
    HORAS_ANALISTA_INTELIGENCIA(14),
    /*Horas Analista Junior de Inteligencia*/
    HORAS_ANALISTA_JR_INTELIGENCIA(15),
    /*Horas Analista de Datos*/
    HORAS_ANALISTA_DATOS(16),
    /*Horas Analista Junior de Datos*/
    HORAS_ANALISTA_JR_DATOS(17),
    /*No encontrado*/
    NO_ENCONTRADO(-1);

    private final int idTipoCal;

    RentabilidadEnum(int idTipoCal) {
        this.idTipoCal = idTipoCal;
    }

    public int getIdTipoCal() {
        return idTipoCal;
    }

    @Override
    public String toString() {
        return "RentabilidadEnum{" +
                "idTipoCal=" + idTipoCal +
                '}';
    }

    public static RentabilidadEnum getValue(int value) {
        for (RentabilidadEnum e : RentabilidadEnum.values()) {
            if (e.idTipoCal == value) {
                return e;
            }
        }
        return RentabilidadEnum.NO_ENCONTRADO;
    }
}
