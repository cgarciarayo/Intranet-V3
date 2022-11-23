package es.futurespace.intranet.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;


public interface GenericRepository<T> {
    Page<T> findAll(Specification<T> spec, Pageable page);

    Optional<T> findById(Integer integer);

    <S extends T> S save(S var1);
}