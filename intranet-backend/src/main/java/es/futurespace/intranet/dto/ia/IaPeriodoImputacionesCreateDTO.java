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

    // Campos Opcionales
    // Si no se proporcionan, serán null en el DTO y luego en la entidad
    private Integer idEstadoImputacion;
    private String observaciones;
    private Integer idCiaValidador;

    // Campos NO Incluidos (Se manejan automáticamente o no aplican en creación)
    // idPeriodoImputacion: Lo genera la base de datos.
    // empleado: Relación ManyToOne, manejada por idCiaEmpleado.
    // estadoImputacion: Relación ManyToOne, manejada por idEstadoImputacion.
    // validador: Relación ManyToOne, manejada por idCiaValidador.
    // idCiaUsuarioAlta: Se obtiene del usuario logueado.
    // fechaAlta: Se establece automáticamente.
    // idCiaUsuarioModi: No aplica en creación (es null).
    // fechaModi: No aplica en creación (es null).
}