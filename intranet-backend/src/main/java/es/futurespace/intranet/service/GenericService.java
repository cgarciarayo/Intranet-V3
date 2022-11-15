package es.futurespace.intranet.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;

public interface GenericService<T, ID extends Serializable> {

    Page<T> findAllBySpecification(String search, Pageable page);

    void deleteById(Integer id) throws InvocationTargetException, IllegalAccessException;

    Object runOneGetById(Field field, Object  o) throws InvocationTargetException, IllegalAccessException;

    Object runGetter(Field field, Object o) throws InvocationTargetException, IllegalAccessException;

    Object runSetter(Object objectRepo, HashMap<Field, Object> objectHashMap) throws InvocationTargetException, IllegalAccessException;

    Object saveNewObject(Object objRepo, Object objNew) throws InvocationTargetException, IllegalAccessException;

    void updateObject(T updateObject) throws InvocationTargetException, IllegalAccessException;

    HashMap<String, Object> getNombreMetodoMapDelete(Object object) throws InvocationTargetException, IllegalAccessException;

    HashMap<String, Object> getNombreMetodoMapUpdate(Object object) throws InvocationTargetException, IllegalAccessException;


}
