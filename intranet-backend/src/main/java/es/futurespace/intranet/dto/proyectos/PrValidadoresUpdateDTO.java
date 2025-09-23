package es.futurespace.intranet.dto.proyectos;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
public class PrValidadoresUpdateDTO {

    private Integer idCiaEmpleado;
    private Integer idProyecto;
    private java.sql.Date fechaInicio;
    private java.sql.Date fechaFin;
    private java.util.Date fechaAlta;
    private Integer idCiaUsuarioAlta;
    private java.util.Date fechaModi;
    private Integer idCiaUsuarioModi;
}