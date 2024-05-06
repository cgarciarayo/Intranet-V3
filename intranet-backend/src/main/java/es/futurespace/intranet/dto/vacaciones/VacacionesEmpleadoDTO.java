package es.futurespace.intranet.dto.vacaciones;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
public class VacacionesEmpleadoDTO {

    @NotNull(message = LogConstants.LOG_VALIDATEIDCIAEMPLEADO)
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
