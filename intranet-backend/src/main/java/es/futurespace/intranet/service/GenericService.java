package es.futurespace.intranet.service;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.persistence.Column;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;

public interface GenericService<T, ID extends Serializable> {

    Page<T> findAllBySpecification(String search, Pageable page);

    void deleteById(Integer id) throws InvocationTargetException, IllegalAccessException;

    HashMap<String, Object> getNombreMetodoMapAll(Object object) throws InvocationTargetException, IllegalAccessException;

    Object runOneGetById(Field field, Object  o) throws InvocationTargetException, IllegalAccessException;

    Object runGetter(Field field, Object o) throws InvocationTargetException, IllegalAccessException;

    Object runSetter(Object objectRepo, HashMap<Field, Object> objectHashMap) throws InvocationTargetException, IllegalAccessException;

    Object saveNewObject(Object objRepo, Object objNew) throws InvocationTargetException, IllegalAccessException;

    void updateProject(PrProyectos newProyecto) throws InvocationTargetException, IllegalAccessException;

}
