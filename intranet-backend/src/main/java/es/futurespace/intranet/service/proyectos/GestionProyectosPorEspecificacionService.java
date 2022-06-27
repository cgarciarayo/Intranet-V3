package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.util.List;

public interface GestionProyectosPorEspecificacionService {


    List<PrProyectos> findAllBySpecification(String search);

    List<PrProyectos> findAllByOrSpecification(String search);
}
