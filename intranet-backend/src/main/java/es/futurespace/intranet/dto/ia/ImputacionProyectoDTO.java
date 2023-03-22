package es.futurespace.intranet.dto.ia;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ImputacionProyectoDTO implements Serializable {
    private Integer idImputacion;
    private IaImputacionesProyectosDTO imputacionProyecto;
    private Float horasImputadas;

    private Date fechaImputacion;
}
