package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class ProyectosCron {

    private final ProyectoRepository proyectoRepository;

    public ProyectosCron(ProyectoRepository proyectoRepository) {
        this.proyectoRepository = proyectoRepository;
    }


}
