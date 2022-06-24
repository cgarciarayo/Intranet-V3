package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.specification.PrProyectosSpecification;
import es.futurespace.intranet.specification.PrProyectosSpecificationsBuilder;
import es.futurespace.intranet.specification.SearchCriteria;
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

        //String operationSetExper = Joiner.on("|").join(SearchOperation.SIMPLE_OPERATION_SET);
        String operationSetExper = new String();
        operationSetExper = String.join("|",SearchOperation.SIMPLE_OPERATION_SET);
        System.out.println(operationSetExper);
        Pattern pattern = Pattern.compile("(\\w+?)(" + operationSetExper + ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),");
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(4), matcher.group(3), matcher.group(5));
        }
            Specification<PrProyectos> spec = builder.build();
            return proyectoRepository.findAll(spec);
    }

    /*public List<PrProyectos> getBySpec(List<String> params) {

        PrProyectosSpecification spec =
                new PrProyectosSpecification(new SearchCriteria(params.get(0), params.get(1), params.get(2)));

        return proyectoRepository.findAll(spec);
    }

    public List<PrProyectos> getBySpecs(String search) {
        PrProyectosSpecificationsBuilder builder = new PrProyectosSpecificationsBuilder();
        Pattern pattern = Pattern.compile("(\\w+?)(:|<|>)(\\w+?),", Pattern.UNICODE_CHARACTER_CLASS);
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(3));
        }

        Specification<PrProyectos> spec = builder.build();
        return proyectoRepository.findAll(spec);
    }*/

}
