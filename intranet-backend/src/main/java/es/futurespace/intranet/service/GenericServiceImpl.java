package es.futurespace.intranet.service;


import es.futurespace.intranet.repository.GenericRepository;
import es.futurespace.intranet.specification.SearchOperation;
import es.futurespace.intranet.specification.SpecificationBuilder;
import es.futurespace.intranet.utils.constants.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.Column;
import javax.persistence.EntityManager;
import javax.persistence.Id;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaUpdate;
import javax.persistence.criteria.Root;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public abstract class GenericServiceImpl<T, J extends GenericRepository> implements GenericService<T, Long> {

    J genericRepository;
    EntityManager entityManager;

    protected GenericServiceImpl(J genericRepository) {
        this.genericRepository = genericRepository;
    }

    protected GenericServiceImpl(J genericRepository, EntityManager entityManager) {
        this.genericRepository = genericRepository;
        this.entityManager = entityManager;
    }


    /*
    Búsqueda por especificaciones, por si acaso se muda a ello en un futuro

    public Page<T> findAllBySpecification(String search, Pageable page) {
        SpecificationBuilder builder = new SpecificationBuilder();
        String operationSetExper = String.join("|", SearchOperation.SIMPLE_OPERATION_SET);
        Pattern pattern = Pattern.compile("(\\p{Punct}?)(\\w+?)(" + operationSetExper + ")(\\p{Punct}?)(\\w+?)(\\p{Punct}?),");
        Matcher matcher = pattern.matcher(search + ",");
        while (matcher.find()) {
            builder.with(matcher.group(1), matcher.group(2), matcher.group(3),
                    matcher.group(5), matcher.group(4), matcher.group(6));
        }
        Specification<T> spec = builder.build();
        return genericRepository.findAll(spec, page);
    }

     */

    /**
     * Actualiza la fecha de Baja del Objeto a partir de su id
     *
     * @param id
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Override
    public void deleteById(Integer id) throws InvocationTargetException, IllegalAccessException {
        Optional<T> optional = genericRepository.findById(id);
        if (optional.isPresent()) {
            T entity = optional.get();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaUpdate<T> deletePedidos = cb.createCriteriaUpdate((Class<T>) entity.getClass());
            Root<T> root = deletePedidos.from((Class<T>) entity.getClass());
            // Se ejecutan los set en BBDD de los campos no nulos
            HashMap<String, Object> objectToMap = getNombreMetodoMapDelete(entity);
            Iterator<String> it = objectToMap.keySet().iterator();
            while (it.hasNext()) {
                String clave = it.next();
                if (clave.equals(Constants.FECHA_BAJA)) {
                    deletePedidos.set(root.get(clave), new Date(System.currentTimeMillis()));
                }
            }

            // Se obtiene el Id del objeto
            Field[] field = entity.getClass().getDeclaredFields();
            Object idClassValue = null;
            for (Field f : field) {
                idClassValue = runOneGetById(f, entity);
                if (idClassValue != null) {
                    deletePedidos.where(cb.equal(root.get(f.getName()), idClassValue));
                    break;
                }
            }
            entityManager.createQuery(deletePedidos).executeUpdate();
        }
    }

    /**
     * Método que actualiza las variables modificadas del objeto existente en el repositorio
     *
     * @param T updateObject
     */
    @Override
    public void updateObject(T updateObject) throws InvocationTargetException, IllegalAccessException {
        // Se obtiene el Id del objeto
        Field[] field = updateObject.getClass().getDeclaredFields();
        String fieldIdName = null;
        Object idClassValue = null;
        for (Field f : field) {
            f.setAccessible(true);
            idClassValue = runOneGetById(f, updateObject);
            if (idClassValue != null) {
                fieldIdName = f.getName();
                break;
            }
        }
        Optional<T> objectSave = genericRepository.findById((Integer) idClassValue);
        if (objectSave.isPresent()) {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaUpdate<T> updateObjects = cb.createCriteriaUpdate((Class<T>) updateObject.getClass());
            Root<T> root = updateObjects.from((Class<T>) updateObject.getClass());
            // Se ejecutan los set en BBDD de los campos no nulos
            HashMap<String, Object> objectToMap = getNombreMetodoMapUpdate(updateObject);
            Iterator<String> it = objectToMap.keySet().iterator();
            while (it.hasNext()) {
                String clave = it.next();
                updateObjects.set(root.get(clave), objectToMap.get(clave));
            }

            if (!fieldIdName.equals(null)) {
                updateObjects.where(cb.equal(root.get(fieldIdName), idClassValue));
            }
            entityManager.createQuery(updateObjects).executeUpdate();
        }
    }

    /**
     * Método que asocia el nombre del atributo con el valor de su metodo get asociado para el Update
     *
     * @param object
     * @return HashMap<String, Object>
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public HashMap<String, Object> getNombreMetodoMapUpdate(Object object) throws InvocationTargetException, IllegalAccessException {
        HashMap<String, Object> objectToMap = new HashMap<String, Object>();
        Field[] field = object.getClass().getDeclaredFields();
        Object result;
        for (Field f : field) {
            f.setAccessible(true);
            Column col = f.getAnnotation(Column.class);
            result = runGetter(f, object);
            if (result != null) {
                if ((!col.nullable()) || (col.updatable())) {
                    objectToMap.put(f.getName(), result);
                }
            }
        }
        return objectToMap;
    }

    /**
     * Método que asocia el nombre del atributo con el valor de su metodo get asociado para del Delete
     *
     * @param object
     * @return HashMap<String, Object>
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public HashMap<String, Object> getNombreMetodoMapDelete(Object object) throws InvocationTargetException, IllegalAccessException {
        HashMap<String, Object> objectToMap = new HashMap<String, Object>();
        Field[] field = object.getClass().getDeclaredFields();
        Object result;
        for (Field f : field) {
            f.setAccessible(true);
            Column col = f.getAnnotation(Column.class);
            if ((col != null)) {
                result = runGetter(f, object);
                objectToMap.put(f.getName(), result);
            }
        }
        return objectToMap;
    }

    /**
     * Método que obtiene el Id de un Objeto a partir de las anotaciones de su atributos
     *
     * @param field
     * @param o
     * @return Object
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public Object runOneGetById(Field field, Object o) throws InvocationTargetException, IllegalAccessException {
        String idFind = null;
        Annotation[] as = field.getAnnotations();
        for (Annotation anot : as) {
            if (anot.annotationType() == Id.class) {
                idFind = field.getName();
            }
        }

        for (Method method : o.getClass().getMethods()) {
            if (((method.getName().startsWith(Constants.GET)) && (method.getName().length() == (idFind.length() + 3)))
                    && method.getName().toLowerCase().endsWith(idFind.toLowerCase())
                    && method.getName().toLowerCase().contains(idFind.toLowerCase())) {
                return method.invoke(o);
            }
        }
        return null;
    }

    /**
     * Método que ejecuta los métodos get de un Objeto
     *
     * @param field Método que esta siendo evaluado
     * @param o     Objeto del que se van a obtener los metodos get
     * @return Object - Valor del objeto devuelto ejecutando los getters correspondientes
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public Object runGetter(Field field, Object o) throws InvocationTargetException, IllegalAccessException {
        for (Method method : o.getClass().getMethods()) {
            if (((method.getName().startsWith(Constants.GET)) && (method.getName().length() == (field.getName().length() + 3)))
                    && method.getName().toLowerCase().endsWith(field.getName().toLowerCase())
                    && method.getName().toLowerCase().contains(field.getName().toLowerCase())) {
                return method.invoke(o);
            }
        }
        return null;
    }

    /**
     * Método que comprueba que un objeto tiene campos requeridos para crear otro objeto no nulos
     *
     * @param objRepo, Object objNew
     * @return PrPedidos
     */
    @Override
    public Object saveNewObject(Object objRepo, Object objNew) throws InvocationTargetException, IllegalAccessException {
        // 1- Se comprueba que campos son nullable = false e insertable = true de la entidad del repositorio y se guardan sus nombres
        HashMap<Field, Object> objectToMap = new HashMap<Field, Object>();
        Field[] fields = objRepo.getClass().getDeclaredFields();
        Object result;
        for (Field field : fields) {
            field.setAccessible(true);
            Column col = field.getAnnotation(Column.class);
            if ((col != null)) {
                result = runGetter(field, objNew);
                if ((!col.nullable()) || (col.insertable())) {
                    objectToMap.put(field, result);
                }
            }
        }
        // 2- Se lanzan los setters asociados al objeto del repositorio de todos los campos no nulos del nuevo objeto
        objRepo = runSetter(objRepo, objectToMap);
        // 3- Se llama al método save del repositorio asociado a la entidad que se pasa como primer parametro
        genericRepository.save(objRepo);
        return objRepo;
    }

    /**
     * Método que modifica los campos que se pueden modificar del objeto
     *
     * @param objectRepo
     * @param objectHashMap
     * @return El objeto modificado.
     */
    public Object runSetter(Object objectRepo, HashMap<Field, Object> objectHashMap) throws InvocationTargetException, IllegalAccessException {
        for (Field field : objectHashMap.keySet()) {
            field.setAccessible(true);
            for (Method method : objectRepo.getClass().getMethods()) {
                if ((method.getName().startsWith(Constants.SET)) && (method.getName().length() == (field.getName().length() + 3))
                        && method.getName().toLowerCase().endsWith(field.getName().toLowerCase())
                        && method.getName().toLowerCase().contains(field.getName().toLowerCase())) {
                    method.invoke(objectRepo, objectHashMap.get(field));
                }
            }
        }
        return objectRepo;
    }


}
