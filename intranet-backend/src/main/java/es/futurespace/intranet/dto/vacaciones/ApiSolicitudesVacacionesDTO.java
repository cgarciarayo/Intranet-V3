package es.futurespace.intranet.dto.vacaciones;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class ApiSolicitudesVacacionesDTO {
    private Integer idCiaEmpleado;

    private Integer idEstadoVacaciones;

    private String descripcion;

    private Date fechaAlta;

    private Integer idCiaUsuarioAlta;

    private Date fechaModi;

    private Integer idCiaUsuarioModi;

    private Integer diasPasadoConsumidos;

    private Integer diasPresenteConsumidos;

    private Integer diasFuturoConsumidos;

    private Integer diasSobreEsfuerzoConsumidos;

    private Integer correoCodError;
}
