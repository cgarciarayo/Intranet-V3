package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.sql.Date;

@Data
public class IAsPasadasDTO {

    private Integer idPeriodoImputacion;

    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private Integer idEstadoImputacion;

    private String estadoImputacion;
}
