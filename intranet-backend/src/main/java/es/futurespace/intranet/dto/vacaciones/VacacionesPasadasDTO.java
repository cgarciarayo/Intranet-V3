package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VacacionesPasadasDTO {

    private Integer idCiaEmpleado;

    private String empleado;

    private String manager;

    private Integer diasVacacionesPasado;

    private Integer diasVacacionesPresente;

    public VacacionesPasadasDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, EmEmpleados manager, Integer diasVacacionesPasado, Integer diasVacacionesPresente) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.empleado = nombre + " " + primerApellido + " " + segundoApellido;
        this.manager = manager != null ? manager.getNombre() + " " + manager.getPrimerApellido() + " " + manager.getSegundoApellido() : null;
        this.diasVacacionesPasado = diasVacacionesPasado;
        this.diasVacacionesPresente = diasVacacionesPresente;
    }
}
