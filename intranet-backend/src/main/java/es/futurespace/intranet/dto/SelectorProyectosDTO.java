package es.futurespace.intranet.dto;

import lombok.Data;

import java.sql.Date;

@Data
public class SelectorProyectosDTO {

    private Integer idProyecto;

    private String nombre;

    private Date fechaInicio;

    private Date fechaFin;

    private String estadoProyecto;

    public SelectorProyectosDTO(Integer idProyecto, String nombre, Date fechaInicio, Date fechaFin, String estadoProyecto) {
        this.idProyecto = idProyecto;
        this.nombre = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estadoProyecto = estadoProyecto;
    }
}
