package es.futurespace.intranet.utils.enums;

/**
 * Corresponde con los valores de las tablas CT_PUESTOS
 */
public enum PuestosEnum {
    NINGUNO(0, "Ninguno", "XXX"),
    ADMINISTRATIVO(1, "Administrativo", "XXX"),
    ANALISTA_JUNIOR_INTELIGENCIA(2, "Analista Junior de Inteligencia", "XXX"),
    ASISTENTE_MARKETING(3, "Asistente de Marketing y Comunicación", "XXX"),
    BECARIO(4, "Becario", "XXX"),
    CONSULTANT(5, "Consultant/BDM", "XXX"),
    DESIGNER(6, "Designer", "XXX"),
    DEVELOPER(7, "Developer", "XXX"),
    DIRECTOR_RRHH(8, "Director de RRHH y Organización", "XXX"),
    DIRECTOR_UNIDAD_NEGOCIO(9, "Director de Unidad de Negocio", "XXX"),
    JEFE_ADMINISTRACION(10, "Jefe de Administración", "XXX"),
    PRESALES(11, "Presales", "XXX"),
    PRODUCT_MANAGER(12, "Product Manager (PM)", "PM"),
    PROJECT_LEADER(13, "Project Leader (PL)", "PL"),
    SPECIALIST(14, "Specialist", "XXX"),
    TAM(15, "Technical Account Manager (TAM)", "TAM"),
    ANALISTA_INTELIGENCIA(16, "Analista de Inteligencia", ""),
    VICEPRESIDENTE(17, "Vicepresidente", ""),
    ANALISTA_DATOS(18, "Analista de Datos", ""),
    ANALISTA_JUNIOR_DATOS(19, "Analista de Datos Junior", ""),
    PRESIDENTE(20, "Presidente", ""),
    SDM(21, "Service Delivery Manager(SDM)", "SDM");

    private final int idPuesto;
    private final String descripcion;
    private final String abreviatura;

    PuestosEnum(int idPuesto, String descripcion, String abreviatura) {
        this.idPuesto = idPuesto;
        this.descripcion = descripcion;
        this.abreviatura = abreviatura;
    }

    public int getIdPuesto() {
        return idPuesto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    @Override
    public String toString() {
        return "PuestosEnum{" +
                "idPuesto=" + idPuesto +
                ", descripcion='" + descripcion + '\'' +
                ", abreviatura='" + abreviatura + '\'' +
                '}';
    }


}
