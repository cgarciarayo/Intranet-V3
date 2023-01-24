package es.futurespace.intranet.dto.ia;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
public class ValidacionIAsHorasDTO {

    private Integer idImputacion;

    private Integer idImputacionProyecto;

    private ValidacionIAsProyectosDTO imputacionProyecto;

    private Date fechaImputacion;

    private Float horasImputadas;

    public ValidacionIAsHorasDTO(Integer idImputacion, Integer idImputacionProyecto, java.util.Date fechaImputacion, Float horasImputadas) {
        this.idImputacion = idImputacion;
        this.idImputacionProyecto = idImputacionProyecto;
        this.fechaImputacion = (Date) fechaImputacion;
        this.horasImputadas = horasImputadas;
    }
}
