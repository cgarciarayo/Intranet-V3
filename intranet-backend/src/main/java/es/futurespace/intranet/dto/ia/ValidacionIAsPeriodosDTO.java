package es.futurespace.intranet.dto.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class ValidacionIAsPeriodosDTO {

    private Integer idPeriodoImputacion;

    private Integer idCiaEmpleado;

    private Date fechaInicio;

    private Date fechaFin;

    private CtEstadosImputaciones estadoImputacion;

    private Integer idEstadoImputacion;

    private String observaciones;

    private Integer idCiaValidador;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    public ValidacionIAsPeriodosDTO(Integer idPeriodoImputacion, Integer idCiaEmpleado, Date fechaInicio, Date fechaFin, CtEstadosImputaciones estadoImputacion, Integer idEstadoImputacion, String observaciones, Integer idCiaValidador, String nombre, String primerApellido, String segundoApellido) {
        this.idPeriodoImputacion = idPeriodoImputacion;
        this.idCiaEmpleado = idCiaEmpleado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoImputacion = estadoImputacion;
        this.idEstadoImputacion = idEstadoImputacion;
        this.observaciones = observaciones;
        this.idCiaValidador = idCiaValidador;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
    }
}


