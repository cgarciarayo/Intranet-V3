package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
public class ConsultaEstadoDTO implements Serializable {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private List<LocalDate> fechaInicio;

    private List<Integer> idEstadoImputacion;

    public ConsultaEstadoDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, List<LocalDate> fechaInicio, List<Integer> idEstadoImputacion) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.fechaInicio = fechaInicio;
        this.idEstadoImputacion = idEstadoImputacion;
    }
}
