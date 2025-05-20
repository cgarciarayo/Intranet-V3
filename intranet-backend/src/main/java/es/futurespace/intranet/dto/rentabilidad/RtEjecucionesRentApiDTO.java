package es.futurespace.intranet.dto.rentabilidad;

import es.futurespace.intranet.entity.mantenimiento.CtTipoCalculoRentabilidad;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import jakarta.persistence.*;

import java.util.Date;

public record RtEjecucionesRentApiDTO(

        Integer idEjecucion,

        Integer idProyecto,

        Integer idTipoCalculoRentabilidad,

        Date mes,

        Double valor,

        Date fechaAlta,

        Integer idCiaUsuarioAlta,

        Date fechaModi,

        Integer idCiaUsuarioModi,

        Boolean editable) {
}
