package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
public class ConsultaEstadoDTO implements Serializable {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private List<LocalDate> fechaInicio;

    private List<Integer> idEstadoImputacion;
}
