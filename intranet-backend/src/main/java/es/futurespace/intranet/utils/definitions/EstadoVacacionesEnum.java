package es.futurespace.intranet.utils.definitions;

/**
 *  Corresponde con los estados de vacaciones definidos en la tabla EM_ESTADOS_VACACIONES
 *
 * */
public enum EstadoVacacionesEnum {
    PPL (10L, "PPL", "Pendiente Validación Project Leader"),
    PM(11L, "PM", "Pendiente Validación Manager"),
    PRRHH(12L, "PRRHH","Pendiente Validación RRHH"),
    RPL(13L, "RPL","Rechazado Project Leader"),
    RM(14L, "RM","Rechazado Manager"),
    RRRHH(15L, "RRRHH", "Rechazado RRHH"),
    V(16L, "V", "Validado"),
    C(17L, "C", "Cancelado"),
    D(18L, "D", "Disfrutado"),
    DPRRHH(19L, "DPRRHH", "Disfrutado Pendiente Validación de RRHH");



    private final Long idEstado;
    private final String estado;
    private final String descripcion;

    EstadoVacacionesEnum(Long idEstado, String estado, String descripcion){
        this.idEstado=idEstado;
        this.estado=estado;
        this.descripcion=descripcion;
    }



//    public static boolean containsValue(String value) {
//        for (EstadoIAConstants status : EstadoIAConstants.values()) {
//            if (status.getValue().equals(value)) {
//                return true;
//            }
//        }
//        throw new IllegalArgumentException("the given parameter doesn't match any IA Status");
//    }

    public Long getIdEstado() {
        return idEstado;
    }

    public String getEstado() {
        return estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return "EstadoVacacionesConstants{" +
                "idEstado=" + idEstado +
                ", estado='" + estado + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
