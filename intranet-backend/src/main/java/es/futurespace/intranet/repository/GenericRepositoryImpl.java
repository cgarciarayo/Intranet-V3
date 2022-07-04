package es.futurespace.intranet.repository;

import es.futurespace.intranet.specification.GenericSpecificationBuilder;
import es.futurespace.intranet.specification.SearchOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import javax.transaction.Transactional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Repository
@Transactional
public class GenericRepositoryImpl<E> implements GenericRepository {

    JpaSpecificationExecutor jpaSpecificationExecutor;

    public Page<E> findAllBySpecification(String search, Pageable page) {


        GenericSpecificationBuilder builder = new GenericSpecificationBuilder();
        String operationSetExper = String.join("|", SearchOperation.SIMPLE_OPERATION_SET);
        Pattern pattern = Pattern.compile("(\\p{Punct}?)(\\w+?)(" + operationSetExper+ ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),");
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(3),
                    matcher.group(5), matcher.group(4), matcher.group(6));
        }
        Specification<E> spec = builder.build();
        return jpaSpecificationExecutor.findAll(spec, page);
    }
}