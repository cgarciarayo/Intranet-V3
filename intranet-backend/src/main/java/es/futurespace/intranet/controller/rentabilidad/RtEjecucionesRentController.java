package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.service.proyectos.OfertasService;
import es.futurespace.intranet.service.rentabilidad.EjecucionesService;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequestMapping
@Log4j2
public class RtEjecucionesRentController {

    private final EjecucionesService ejecucionesService;

    public RtEjecucionesRentController(EjecucionesService ejecucionesService){
        this.ejecucionesService = ejecucionesService;
    }

    @GetMapping(value = "/getEjecucionesCreadasOModificadas/{fecha}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<RtEjecucionesRent> getEjecucionesCreadasOModificadasDesde(
            @PathVariable("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fecha,
            Pageable pageable) {
        return ejecucionesService.obtenerEjecucionesCreadasOModificadasDesde(fecha, pageable);
    }
}
