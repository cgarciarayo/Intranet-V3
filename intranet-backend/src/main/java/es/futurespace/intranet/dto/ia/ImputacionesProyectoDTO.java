package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.util.List;

@Data
public class ImputacionesProyectoDTO {

    private Integer idProyecto;

    private String cliente;

    private String nombreProyecto;

    private String unidadEjecucion;

    private EmpleadosIaDTO empleados;

    private List<Float> horasJornada;

    private Integer idEstadoImputacion;

    /**
     * Contructor por defecto
     **/
    public ImputacionesProyectoDTO() {
    }

    /**
     * Contructor con parámetros
     **/
    public ImputacionesProyectoDTO(Integer idProyecto, String cliente, String nombreProyecto, String unidadEjecucion, EmpleadosIaDTO empleados, List<Float> horasJornada) {
        this.idProyecto = idProyecto;
        this.cliente = cliente;
        this.nombreProyecto = nombreProyecto;
        this.unidadEjecucion = unidadEjecucion;
        this.empleados = empleados;
        this.horasJornada = horasJornada;
    }
}


