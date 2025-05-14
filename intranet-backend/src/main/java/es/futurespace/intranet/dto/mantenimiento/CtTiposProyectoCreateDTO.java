package es.futurespace.intranet.dto.mantenimiento;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

import java.util.Date;

@Data
@NoArgsConstructor
public class CtTiposProyectoCreateDTO {

    @NotBlank(message = "El nombre del tipo de proyecto es obligatorio") // No debe ser null ni vacío ni solo espacios
    private String nombre;

    private Date fechaAlta;

    private Integer idCiaUsuarioAlta;

    private Date fechaModi;
    private Integer idCiaUsuarioModi;

    private Date fechaBaja;
    private Integer idCiaUsuarioBaja;



}
