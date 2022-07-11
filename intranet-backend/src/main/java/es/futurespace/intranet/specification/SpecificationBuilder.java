package es.futurespace.intranet.specification;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public class SpecificationBuilder {

    private final List<SearchCriteria> params;

    public SpecificationBuilder() {params = new ArrayList<>();}


    public final SpecificationBuilder with(final String key, final String operation, final String value, final String prefix, final String suffix) {
        return with(null, key, operation, value, prefix, suffix);
    }


    public final SpecificationBuilder with(final String orPredicate, final String key, final String operation, final String value, final String prefix, final String suffix) {
        SearchOperation op = SearchOperation.getSimpleOperation(operation.charAt(0));
        if (op != null) {
            if (op == SearchOperation.EQUALITY) { // the operation may be complex operation
                final boolean startWithAsterisk = prefix != null && prefix.contains(SearchOperation.ZERO_OR_MORE_REGEX);
                final boolean endWithAsterisk = suffix != null && suffix.contains(SearchOperation.ZERO_OR_MORE_REGEX);

                if (startWithAsterisk && endWithAsterisk) {
                    op = SearchOperation.CONTAINS;
                } else if (startWithAsterisk) {
                    op = SearchOperation.ENDS_WITH;
                } else if (endWithAsterisk) {
                    op = SearchOperation.STARTS_WITH;
                }
            }
            params.add(new SearchCriteria(orPredicate, key, op, value));
        }
        return this;
    }

    /**
     * Método para construir la especificación de búsqueda, interpretando las cadenas de texto con los parámetros
     * @param String
     * @return this
     * **/
    public <T> org.springframework.data.jpa.domain.Specification<T> build() {
        if (params.size() == 0) {
            return null;
        }
        org.springframework.data.jpa.domain.Specification<T> result = new Specification<>(params.get(0));

        for (int i = 1; i < params.size(); i++) {
            result = params.get(i).isOrPredicate()
                    ? org.springframework.data.jpa.domain.Specification.where(result).or(new Specification<>(params.get(i)))
                    : org.springframework.data.jpa.domain.Specification.where(result).and(new Specification<>(params.get(i)));
        }
        return result;
    }
}