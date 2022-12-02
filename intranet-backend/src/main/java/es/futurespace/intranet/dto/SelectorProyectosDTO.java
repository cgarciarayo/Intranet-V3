package es.futurespace.intranet.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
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
