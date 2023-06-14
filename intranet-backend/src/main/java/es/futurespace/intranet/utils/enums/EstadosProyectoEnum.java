package es.futurespace.intranet.utils.enums;

import java.util.EnumSet;

/**
 * Corresponde con los valores de las tablas CT_ESTADOS_PROYECTO
 */
public enum EstadosProyectoEnum {
    PROPUESTA(3, "PROPUESTA"),
    ACUERDO(4, "ACUERDO"),
    PEDIDO(6, "PEDIDO"),
    FINALIZADO(351, "FINALIZADO"),
    GARANTIA(352,"GARANTIA"),
    PERDIDA(5, "PERDIDA"),
    CIERRE(7, "CIERRE"),
    PREOPORTUNIDAD(8858, "PREOPORTUNIDAD"),
    CUALIFICACION(8859, "CUALIFICACIÓN"),
    PROSPECTO(1,"PROSPECTO");

    public static final EnumSet<EstadosProyectoEnum> ESTADOS_ACTIVOS = EnumSet.of(PROPUESTA, ACUERDO, PEDIDO);
    public static final EnumSet<EstadosProyectoEnum> ESTADOS_CERRADOS = EnumSet.of(GARANTIA, FINALIZADO, PERDIDA, CIERRE);
    public static final EnumSet<EstadosProyectoEnum> ESTADOS_CON_RENTABILIDAD = EnumSet.of(ACUERDO, PEDIDO);
    public static final EnumSet<EstadosProyectoEnum> ESTADOS_ADMIN = EnumSet.of(PREOPORTUNIDAD,CUALIFICACION,PROSPECTO);
    private final int idEstadoProyecto;
    private final String nombre;

    EstadosProyectoEnum(int idEstadoProyecto, String nombre) {
        this.idEstadoProyecto = idEstadoProyecto;
        this.nombre = nombre;
    }

    public int getIdEstadoProyecto() {
        return idEstadoProyecto;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return "EstadosProyectoEnum{" +
                "idEstadoProyecto=" + idEstadoProyecto +
                ", nombre='" + nombre + '\'' +
                '}';
    }
}
