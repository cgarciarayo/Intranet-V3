package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;


@Data
@NoArgsConstructor
public class IaPeriodoImputacionesCreateDTO {

    // Campos Obligatorios al crear un periodo de imputación
    @NotNull(message = "El ID del empleado (idCiaEmpleado) es obligatorio")
    private Integer idCiaEmpleado;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private java.sql.Date fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    private java.sql.Date fechaFin;

    @NotNull(message = "El ID del usuario de alta (idCiaUsuarioAlta) es obligatorio")
    private Integer idCiaUsuarioAlta;

    @NotNull(message = "La fecha de alta (fechaAlta) es obligatoria")
    private java.util.Date fechaAlta;

    // Campos Opcionales
    // Si no se proporcionan, serán null en el DTO y luego en la entidad
    private Integer idEstadoImputacion;
    private String observaciones;
    private Integer idCiaValidador;
    private Integer idCiaUsuarioModi;
    private java.util.Date fechaModi;
}