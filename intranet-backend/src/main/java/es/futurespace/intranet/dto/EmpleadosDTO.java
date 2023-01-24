package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;

import java.util.List;

@Data
public class EmpleadosDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private List<CtRoles> roles;

    private CtOficinas oficina;

    private CtPuestos puesto;

    private List<Integer> idRoles;

    private String nombreCompletoManager;

    public EmpleadosDTO() {
    }

    public EmpleadosDTO(Integer idCiaEmpleado, List<Integer> idRoles) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.idRoles = idRoles;
    }

    public EmpleadosDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, List<CtRoles> roles, CtOficinas oficina, CtPuestos puesto) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.roles = roles;
        this.oficina = oficina;
        this.puesto = puesto;
    }
    public EmpleadosDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, List<CtRoles> roles, CtOficinas oficina, CtPuestos puesto, String nombreCompletoManager) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.roles = roles;
        this.oficina = oficina;
        this.puesto = puesto;
        this.nombreCompletoManager = nombreCompletoManager;
    }
}
