package es.futurespace.intranet.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


@Repository
@Transactional
public interface GenericRepository<E>{
    Page<E> findAllBySpecification(String search, Pageable page);
}
