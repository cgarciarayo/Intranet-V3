package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GestionProyectosPorEspecificacionService {


    Page<PrProyectos> findAllBySpecification(String search, Pageable page);

    Page<PrProyectos> findAllBySpecs(String search, Pageable page);
}
