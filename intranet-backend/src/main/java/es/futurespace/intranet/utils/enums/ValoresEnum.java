package es.futurespace.intranet.utils.enums;

/**
 * Estos valores corresponden con la tabla CM_VALORES y
 * se utilizan para el calculo de dias de validacion en diferentes casos
 */
public enum ValoresEnum {

    DIAS_VALIDACION_RT(1, 1, "Dias de validacion para el jefe de proyecto", RolesEnum.ROLE_JEFE_PROYECTO.getNombre(), "4"),
    DIAS_VALIDACION_MANAGER(2, 1, "Dias de validacion para el manager", RolesEnum.ROLE_MANAGER.getNombre(), "4"),
    DIAS_MODIFICACION_DESPUES_RECHAZO(3, 2, "Dias de modificación después de rechazo", RolesEnum.ROLE_USER.getNombre(), "100"),
    DIAS_VALIDACION_VALIDADOR(4, 1, "Dias de validacion para el validador", RolesEnum.ROLE_VALIDADOR.getNombre(), "4"),
    DIAS_AVISO_ANTES_FIN_PROYECTO(5, 3, "Días aviso antes de finalización proyecto", RolesEnum.ROLE_JEFE_PROYECTO.getNombre(), "3"),
    DIAS_AVISO_CICLO_ESTADO_PROPUESTA_30DIAS(6, 3, "Días finalización ciclo Propuesta con Oferta", RolesEnum.ROLE_RESP_COMERCIAL.getNombre(), "30"),
    DIAS_AVISO_CICLO_ESTADO_PROPUESTA_60DIAS(7, 4, "Días finalización ciclo Propuesta sin Oferta", RolesEnum.ROLE_RESP_COMERCIAL.getNombre(), "60"),
    UMBRAL_NOTIFICACION_CONEXION_PROLONGADA(11, 5, "Umbral de notificación por permanecer en estado conectado", RolesEnum.ROLE_USER.getNombre(), "10"),
    PERIODO_NOTIFICACION_CONEXION_PROLONGADA(12, 6, "Periodo de notificación por permanecer en estado conectado", RolesEnum.ROLE_USER.getNombre(), "2"),
    UMBRAL_CORTE_CONEXION(13, 7, "Umbral de corte de fichaje", RolesEnum.ROLE_USER.getNombre(), "16");

    private final int id;
    private final Integer tipo;
    private final String descripcion;
    private final String clave;
    private final String valor;

    ValoresEnum(int id, Integer tipo, String descripcion, String clave, String valor) {
        this.id = id;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.clave = clave;
        this.valor = valor;
    }


    public int getId() {
        return id;
    }

    public Integer getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getClave() {
        return clave;
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return "ValoresConstants{" +
                "id=" + id +
                ", tipo='" + tipo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", clave='" + clave + '\'' +
                ", valor='" + valor + '\'' +
                '}';
    }
}
