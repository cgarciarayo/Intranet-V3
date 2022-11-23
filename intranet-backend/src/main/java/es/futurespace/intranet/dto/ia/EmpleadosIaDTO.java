package es.futurespace.intranet.dto.ia;

import lombok.Data;
import org.springframework.data.util.Pair;

import java.util.List;

@Data
public class EmpleadosIaDTO {

    private Integer idCiaEmpleado;

    private String nombre;

    private String primerApellido;

    private String segundoApellido;

    private String puesto;

    private String oficina;

    private List<Pair<Float, Integer>> horasImputadas;

    private String actividad;

    private List<String> fechaImputacion;

    private Float horasTotales;

    /**
     * Contructor por defecto
     **/
    public EmpleadosIaDTO() {
    }

    /**
     * Contructores con parámetros
     **/
    public EmpleadosIaDTO(Integer idCiaEmpleado, String nombre, String primerApellido, String segundoApellido, String puesto, String oficina, List<Pair<Float, Integer>> horasImputadas, String actividad, List<String> fechaImputacion, Float horasTotales) {
        this.idCiaEmpleado = idCiaEmpleado;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.puesto = puesto;
        this.oficina = oficina;
        this.horasImputadas = horasImputadas;
        this.actividad = actividad;
        this.fechaImputacion = fechaImputacion;
        this.horasTotales = horasTotales;
    }
}
