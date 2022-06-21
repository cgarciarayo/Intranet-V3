package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.util.List;

public interface GestionProyectosPorEspecificacionService {


    List<PrProyectos> getBySpec(List<String> params);

    List<PrProyectos> getBySpecs(String search);
}
