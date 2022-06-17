package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.specification.PrProyectosSpecification;
import es.futurespace.intranet.specification.SearchCriteria;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class GestionProyectosPorEspecificacionServiceImpl {

    @Autowired
    ProyectoRepository proyectoRepository;

    List<PrProyectos> getBySpec(String key,String operation,String value) {

        PrProyectosSpecification spec =
                new PrProyectosSpecification(new SearchCriteria(key, operation, value));

        List<PrProyectos> result = proyectoRepository.findAll(spec);
        return result;
    }
}
