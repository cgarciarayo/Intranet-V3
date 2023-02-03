package es.futurespace.intranet.utils.enums;

import java.util.EnumSet;

/**
 * Correspondencia con los tipos de calculo de la tabla PR_TIPOS_CALCULO_RENTABILIDAD
 */
public enum RentabilidadEnum {

    GRADO_AVANCE(1, "Grado de avance"),
    DISTRIBUCION_INGRESOS(2, "Distribución de ingresos"),
    HORAS_TOTAL(3, "Horas total"),
    HORAS_OTROS(4, "Horas otros"),
    HORAS_PL(5, "Horas PL"),
    HORAS_DESIGNER(6, "Horas Designer"),
    HORAS_DEVELOPER(7, "Horas Developer"),
    OTROS_COSTES(8, "Otros costes"),
    COSTES_TOTAL(9, "Coste total"),
    MARGEN_BRUTO(10, "Margen bruto"),
    PORC_RENTABILIDAD(11, "% Rentabilidad"),
    DISTRIBUCION_INICIAL(12, "Distribucion de ingresos inicial"),
    HORAS_BECARIO(13, "Horas Becario"),
    HORAS_ANALISTA_INTELIGENCIA(14, "Horas Analista de Inteligencia"),
    HORAS_ANALISTA_JR_INTELIGENCIA(15, "Horas Analista Junior de Inteligencia"),
    HORAS_ANALISTA_DATOS(16, "Horas Analista de Datos"),
    HORAS_ANALISTA_JR_DATOS(17, "Horas Analista Junior de Datos"),
    NO_ENCONTRADO(-1, "No encontrado");

    public final static EnumSet<RentabilidadEnum> FILAS_EDITABLES = EnumSet.of(
            GRADO_AVANCE,
            HORAS_ANALISTA_DATOS,
            HORAS_ANALISTA_JR_DATOS,
            HORAS_ANALISTA_INTELIGENCIA,
            HORAS_ANALISTA_JR_INTELIGENCIA,
            HORAS_BECARIO,
            HORAS_DEVELOPER,
            HORAS_DESIGNER,
            HORAS_OTROS,
            HORAS_PL,
            OTROS_COSTES
    );

    private final int idTipoCal;
    private final String descripcion;

    RentabilidadEnum(int idTipoCal, String descripcion) {
        this.idTipoCal = idTipoCal;
        this.descripcion = descripcion;
    }

    public int getIdTipoCal() {
        return idTipoCal;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return "RentabilidadEnum{" +
                "idTipoCal=" + idTipoCal +
                ", descripcion='" + descripcion + '\'' +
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
