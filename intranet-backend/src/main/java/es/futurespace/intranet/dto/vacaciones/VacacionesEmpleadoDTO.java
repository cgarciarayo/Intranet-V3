package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.dto.EmpleadosDTO;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VacacionesEmpleadoDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String email;

    private EmpleadosDTO manager;

    public VacacionesEmpleadoDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String email, EmpleadosDTO manager) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
        this.manager = manager;
    }
}
