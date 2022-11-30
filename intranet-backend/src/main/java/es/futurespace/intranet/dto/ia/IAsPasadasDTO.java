package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class IAsPasadasDTO {

    private Integer idPeriodoImputacion;

    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private Integer idEstadoImputacion;

    private String estadoImputacion;

    /**
     * Constructor con parámetros
     **/
    public IAsPasadasDTO(Integer idPeriodoImputacion, Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, Integer idEstadoImputacion, String estadoImputacion) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idEstadoImputacion = idEstadoImputacion;
        this.estadoImputacion = estadoImputacion;
    }
}
