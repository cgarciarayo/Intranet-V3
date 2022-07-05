package es.futurespace.intranet.service.proyectos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.Serializable;

public interface GenericService<T, ID extends Serializable> {

    Page<T> findAllBySpecification(String search, Pageable page);
}
