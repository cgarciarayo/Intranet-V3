package es.futurespace.intranet.utils.enums;

public enum EstadoVacacionesEnum {

    PENDIENTE_PL (10, "Pendiente", "Pendiente Validación Project Leader"),
    PENDIENTE_MANAGER (11, "Pendiente", "Pendiente Validación Manager"),
    PENDIENTE_RRHH (12, "Pendiente", "Pendiente Validación RRHH"),
    RECHAZADA_PL (13, "Rechazada", "Rechazada Project Leader"),
    RECHAZADA_MANAGER (14, "Rechazada", "Rechazada Manager"),
    RECHAZADA_RRHH (15, "Rechazada", "Rechazada RRHH"),
    VALIDADA (16, "Validada", "Validada"),
    CANCELADA (17, "Cancelada", "Cancelada por el usuario"),
    DISFRUTADA (18, "Disfrutado", "Disfrutada"),
    DISFRUTADA_PENDIENTE_RRHH (19, "Disfrutada/Pendiente", "Disfrutada Pendiente Validación de RRHH");


    private final Integer idEstadoVacaciones;
    private final String estado;
    private final String descripcion;

    EstadoVacacionesEnum(Integer idEstadoVacaciones, String estado, String descripcion) {
        this.idEstadoVacaciones=idEstadoVacaciones;
        this.estado=estado;
        this.descripcion=descripcion;
    }

    public Integer getIdEstadoVacaciones() {
        return idEstadoVacaciones;
    }
    public String getEstado() {
        return estado;
    }
    public String getDescripcion() {
        return descripcion;
    }
}
