package es.futurespace.intranet.utils.enums;

public enum RolesEnum {

    ROLE_ADMIN(1, "ROLE_ADMIN"),
    ROLE_ADMINIQA(2, "ROLE_ADMINIQA"),
    ROLE_COMUNICACION(3, "ROLE_COMUNICACION"),
    ROLE_DIRECTOR(4, "ROLE_DIRECTOR"),
    ROLE_JEFE_PROYECTO(5, "ROLE_JEFE_PROYECTO"),
    ROLE_MANAGER(6, "ROLE_MANAGER"),
    ROLE_RESP_COMERCIAL(7, "ROLE_RESP_COMERCIAL"),
    ROLE_USER(8, "ROLE_USER"),
    ROLE_VALIDADOR(9, "ROLE_VALIDADOR");

    private final int idRol;
    private final String nombre;

    RolesEnum(int idRol, String nombre) {
        this.idRol = idRol;
        this.nombre = nombre;
    }

    public int getIdRol() {
        return idRol;
    }

    public String getNombre() {
        return nombre;
    }

}
