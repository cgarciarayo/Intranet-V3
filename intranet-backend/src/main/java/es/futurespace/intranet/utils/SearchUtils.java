package es.futurespace.intranet.utils;

import es.futurespace.intranet.specification.GenericSpecificationsBuilder;
import es.futurespace.intranet.specification.SearchOperation;
import org.springframework.data.jpa.domain.Specification;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchUtils {
    public static <T> Specification<T> buildSpecificationFromQuery(String query) {
        GenericSpecificationsBuilder<T> builder = new GenericSpecificationsBuilder<>();
        String operationSetExper = String.join("|", SearchOperation.SIMPLE_OPERATION_SET);
        Pattern pattern = Pattern.compile("(\\w+?)(" + operationSetExper + ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),", Pattern.UNICODE_CHARACTER_CLASS);
        Matcher matcher = pattern.matcher(query + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(4), matcher.group(3), matcher.group(5));
        }

        return builder.build();
    }
}
