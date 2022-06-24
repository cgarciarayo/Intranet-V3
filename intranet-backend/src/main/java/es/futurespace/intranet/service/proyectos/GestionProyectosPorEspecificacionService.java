package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.util.List;

public interface GestionProyectosPorEspecificacionService {


    public List<PrProyectos> findAllBySpecification(String search);
}
