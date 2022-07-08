package es.futurespace.intranet.service.proyectos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;

public interface GenericService<T, ID extends Serializable> {

    Page<T> findAllBySpecification(String search, Pageable page);

    void deleteById(Integer id) throws InvocationTargetException, IllegalAccessException;

    HashMap<String, Object> getNombreMetodoMapAll(Object object) throws InvocationTargetException, IllegalAccessException;

    Object runOneGetById(Field field, Object  o) throws InvocationTargetException, IllegalAccessException;

    Object runGetter(Field field, Object o) throws InvocationTargetException, IllegalAccessException;
}
