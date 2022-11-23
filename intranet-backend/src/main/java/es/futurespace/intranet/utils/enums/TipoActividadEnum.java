package es.futurespace.intranet.utils.enums;

/**
 * Corresponde con las actividaes de la tabla EM_TIPOS_ACTIVIDAD (Se usan al imputar)
 */
public enum TipoActividadEnum {

    VACACIONES(1, "Vacaciones"),
    FIESTAS_OFICIALES(2, "Fiestas Oficiales"),
    ENFERMEDAD(3, "Enfermedad"),
    PERMISO_REGLAMENTARIO(4, "Permisos Reglamentarios"),
    FORMACION_INTERNA(5, "Formacion Interna"),
    FORMACION_EXTERNA(6, "Formacion Externa"),
    REUNION_CLIENTE_PROVEDOR(7, "Reuniones con Cliente/Proveedor"),
    REUNIONES_INTERNAS(8, "Reuniones Internas"),
    ORGANIZACION_PLANIFICACION_UNIDAD_EJECUCION(9, "Organizacion y Planificacion Unidad (de Negocio/de Ejecución)"),
    BUSQUEDA_INFORMACION(10, "Busqueda de Informacion/Documentacion"),
    TIEMPO_SIN_ASIGNAR(11, "Tiempo sin Asignar (no cargable a proyecto)"),
    ENTREVISTA_SELECION(12, "Entrevistas Selección"),
    DIA_FUTURESPACE(13, "Dias Future Space"),
    DIA_COMPENSACION_SOBREESFUERZO(14, "Dias Compensacion por Sobreesfuerzos Extras"),
    DIA_ADICIONALES_VACACIONES(15, "Dias Adicionales de Vacaciones"),
    PERMISO_IT_AT(16, "Permisos por IT o AT"),
    PERMISO_MATERNIDAD_PATERNIDAD(17, "Permisos por Maternidad/Paternidad"),
    PERMISO_MATRIMONIO(18, "Permiso por Matrimonio"),
    MANGEMENT(19, "Management"),
    ACTIVIDAD_COMERCIAL_PREVENTA(20, "Actividad Comercial/Preventa"),
    DESARROLLO_PROYECTO_PRODUCTO(21, "Desarrollo del Proyecto/Producto");

    private final String descripcion;
    private final Integer idActividad;

    TipoActividadEnum(Integer idActividad, String descripcion) {
        this.idActividad = idActividad;
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Integer getIdActividad() {
        return idActividad;
    }
}
