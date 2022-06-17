package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;

import java.util.List;

public interface GestionProyectosPorEspecificacionService {


    List<PrProyectos> getBySpec(String key,String operation,String value);
}
