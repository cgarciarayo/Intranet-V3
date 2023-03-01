package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@Service
@EnableScheduling
@Log4j2
public class ProyectosCron {

    private final ProyectoRepository proyectoRepository;

    public ProyectosCron(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }


}
