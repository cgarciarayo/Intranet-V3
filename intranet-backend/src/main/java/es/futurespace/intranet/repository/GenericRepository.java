package es.futurespace.intranet.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;


public interface GenericRepository<T>{
    Page<T> findAll(Specification<T> spec, Pageable page);
}