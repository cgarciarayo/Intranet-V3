package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.specification.PrProyectosSpecificationsBuilder;
import es.futurespace.intranet.specification.SearchOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GestionProyectosPorEspecificacionServiceImpl implements GestionProyectosPorEspecificacionService {

    @Autowired
    ProyectoRepository proyectoRepository;


    public List<PrProyectos> findAllBySpecification(String search) {

        PrProyectosSpecificationsBuilder builder = new PrProyectosSpecificationsBuilder();
        String operationSetExper = String.join("|",SearchOperation.SIMPLE_OPERATION_SET);
        Pattern pattern = Pattern.compile("(\\w+?)(" + operationSetExper + ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),");
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(4), matcher.group(3), matcher.group(5));
        }
            Specification<PrProyectos> spec = builder.build();
            return proyectoRepository.findAll(spec);
    }

    public List<PrProyectos> findAllByOrSpecification(String search) {

        PrProyectosSpecificationsBuilder builder = new PrProyectosSpecificationsBuilder();
        String operationSetExper = String.join("|",SearchOperation.SIMPLE_OPERATION_SET);
        Pattern pattern = Pattern.compile("(\\p{Punct}?)(\\w+?)(" + operationSetExper+ ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),");
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(3),
                    matcher.group(5), matcher.group(4), matcher.group(6));
        }
        Specification<PrProyectos> spec = builder.build();
        return proyectoRepository.findAll(spec);
    }
}
