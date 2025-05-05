package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
public class IaPeriodoImputacionesUpdateDTO {

    //Campos Editables, no se incluye idPeriodoImputacion

    private Integer idCiaEmpleado;

    private java.sql.Date fechaInicio;

    private java.sql.Date fechaFin;

    private Integer idEstadoImputacion;

    private String observaciones;

    private Integer idCiaValidador;

    private Integer idCiaUsuarioAlta;

    private Date fechaAlta;

    // idCiaUsuarioModi y fechaModi serán establecidos por el servicio.

}