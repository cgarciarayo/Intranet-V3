package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.GenericRepository;
import es.futurespace.intranet.specification.SpecificationBuilder;
import es.futurespace.intranet.specification.SearchOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public abstract class GenericServiceImpl<T, J extends GenericRepository> implements GenericService<T, Long> {

    J genericRepository;
    public GenericServiceImpl(J genericRepository) {
        this.genericRepository= genericRepository;
    }


    public Page<T> findAllBySpecification(String search, Pageable page) {
        SpecificationBuilder builder = new SpecificationBuilder();
        String operationSetExper = String.join("|", SearchOperation.SIMPLE_OPERATION_SET);
        Pattern pattern = Pattern.compile("(\\p{Punct}?)(\\w+?)(" + operationSetExper + ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),");
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(3),
                    matcher.group(5), matcher.group(4), matcher.group(6));
        }
        Specification<T> spec = builder.build();
        return genericRepository.findAll(spec, page);
    }
}
