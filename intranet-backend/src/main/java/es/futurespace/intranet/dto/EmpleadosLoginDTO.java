package es.futurespace.intranet.dto;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.entity.mantenimiento.CtRoles;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class EmpleadosLoginDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private List<CtRoles> roles;

    private CtOficinas oficina;

    private CtPuestos puesto;

    private Integer diasVacacionesPasado;

    private Integer diasVacacionesPresente;

    private Integer diasVacacionesTotal;

    private Integer diasSobreesfuerzo;

    private boolean vacacionesPasadoNoCaducan;

    public EmpleadosLoginDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, List<CtRoles> roles, CtOficinas oficina, CtPuestos puesto, Integer diasVacacionesPasado, Integer diasVacacionesPresente, Integer diasVacacionesTotal, Integer diasSobreesfuerzo, boolean vacacionesPasadoNoCaducan) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.roles = roles;
        this.oficina = oficina;
        this.puesto = puesto;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.diasVacacionesPresente = diasVacacionesPresente;
        this.diasVacacionesTotal = diasVacacionesTotal;
        this.diasSobreesfuerzo = diasSobreesfuerzo;
        this.vacacionesPasadoNoCaducan = vacacionesPasadoNoCaducan;
    }
}
