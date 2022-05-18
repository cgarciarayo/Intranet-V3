package es.futurespace.intranet.utils.enums;

/**
 * Estados en los que puede estar una IA
 *
 * */
@Deprecated
public enum EstadoIAEnum {
    TODOS(""),
    COMPLETADO("C"),
    MODIFICADO("M"),
    RECHAZADO("R"),
    VALIDADO("V"),
    PENDIENTE("P"),
    EXENTO("E");

    // Atencion: ConsultaEstadoExcelView esta hecho de tal manera que falla al utilizar estas constantes,
    // se ha dejado como estaba pero es necesario que esto se cambie a futuro cuando se revise junto al front

    private final String value;

    EstadoIAEnum(String value){
        this.value=value;
    }

    public String getValue() {
        return value;
    }

    /*Check if the value is of any of the enums*/
    public static boolean containsValue(String value) {
        for (EstadoIAEnum status : EstadoIAEnum.values()) {
            if (status.getValue().equals(value)) {
                return true;
            }
        }
        throw new IllegalArgumentException("the given parameter doesn't match any IA Status");
    }

}
