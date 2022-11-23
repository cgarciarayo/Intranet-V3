package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.sql.Date;

@Data
public class ImputacionesEmpleadoDTO {

    private Integer codigo;

    private String nombre;

    private String unidad;

    private String actividad;

    private Date fecha;

    private Float horasImputadas;

    private String estado;
}
