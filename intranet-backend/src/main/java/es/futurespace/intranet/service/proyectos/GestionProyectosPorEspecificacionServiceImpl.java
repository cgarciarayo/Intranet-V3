package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.specification.PrProyectosSpecification;
import es.futurespace.intranet.specification.SearchCriteria;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestionProyectosPorEspecificacionServiceImpl implements GestionProyectosPorEspecificacionService{

    @Autowired
    ProyectoRepository proyectoRepository;


    public List<PrProyectos> getBySpec(List<String> params) {

        PrProyectosSpecification spec =
                new PrProyectosSpecification(new SearchCriteria(params.get(0), params.get(1), params.get(2)));

        return proyectoRepository.findAll(spec);
    }
}
