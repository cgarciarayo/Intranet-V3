package es.futurespace.intranet.dto.proyectos;

import java.util.Date;

public record PrEquiposTrabajoApiDTO(
        Integer idEquipoTrabajo,
        Integer idCiaEmpleado,
        Integer idProyecto,
        Date fechaAlta,
        Integer idCiaUsuarioAlta,
        Date fechaModi,
        Integer idCiaUsuarioModi,
        Integer dedicacion,
        Date fechaInicio,
        Date fechaFin,
        Integer estado
) {
}
