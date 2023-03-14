package es.futurespace.intranet.utils.enums;

import es.futurespace.intranet.utils.constants.Constants;

import java.util.Arrays;

public enum EstadoVacacionesEnum {

    PENDIENTE_PL(10, Constants.PENDIENTE_STR, "Pendiente Validación Project Leader"),
    PENDIENTE_MANAGER(11, Constants.PENDIENTE_STR, "Pendiente Validación Manager"),
    PENDIENTE_RRHH(12, Constants.PENDIENTE_STR, "Pendiente Validación RRHH"),
    RECHAZADA_PL(13, Constants.RECHAZADA_STR, "Rechazada Project Leader"),
    RECHAZADA_MANAGER(14, Constants.RECHAZADA_STR, "Rechazada Manager"),
    RECHAZADA_RRHH(15, Constants.RECHAZADA_STR, "Rechazada RRHH"),
    VALIDADA(16, Constants.VALIDADA_STR, "Validada"),
    CANCELADA(17, "Cancelada", "Cancelada"),
    DISFRUTADA(18, "Disfrutado", "Disfrutada"),
    DISFRUTADA_PENDIENTE_RRHH(19, "Disfrutada/Pendiente", "Disfrutada Pendiente Validación de RRHH");

    private final Integer idEstadoVacaciones;
    private final String estado;
    private final String descripcion;

    EstadoVacacionesEnum(Integer idEstadoVacaciones, String estado, String descripcion) {
        this.idEstadoVacaciones = idEstadoVacaciones;
        this.estado = estado;
        this.descripcion = descripcion;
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

    public static boolean isPendiente(Integer idEstadoVacaciones) {
        return Arrays.asList(
                PENDIENTE_PL.getIdEstadoVacaciones(),
                PENDIENTE_MANAGER.getIdEstadoVacaciones(),
                PENDIENTE_RRHH.getIdEstadoVacaciones()).contains(idEstadoVacaciones);
    }

    public static boolean isRechazada(Integer idEstadoVacaciones) {
        return Arrays.asList(
                RECHAZADA_PL.getIdEstadoVacaciones(),
                RECHAZADA_MANAGER.getIdEstadoVacaciones(),
                RECHAZADA_RRHH.getIdEstadoVacaciones()).contains(idEstadoVacaciones);
    }

    @Override
    public String toString() {
        return "EstadoVacacionesEnum{" +
                "idEstadoVacaciones=" + idEstadoVacaciones +
                ", estado='" + estado + '\'' +
                ", descripcion='" + descripcion + '\'' +
                '}';
    }
}
