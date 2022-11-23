package es.futurespace.intranet.utils.enums;

/**
 * Corresponde con los valores de las tablas CT_ESTADOS_PROYECTO
 */
public enum EstadosProyectoEnum {
    PROPUESTA(3, "PROPUESTA"),
    ACUERDO(4, "ACUERDO"),
    PEDIDO(6, "PEDIDO"),
    FINALIZADO(351, "FINALIZADO"),
    PERDIDA(5, "PERDIDA"),
    CIERRE(7, "CIERRE");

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
