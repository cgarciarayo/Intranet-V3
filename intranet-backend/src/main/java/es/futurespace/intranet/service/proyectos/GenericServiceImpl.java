package es.futurespace.intranet.service.proyectos;


import es.futurespace.intranet.repository.GenericRepository;
import es.futurespace.intranet.specification.SpecificationBuilder;
import es.futurespace.intranet.specification.SearchOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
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
        this.genericRepository= genericRepository;
    }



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

    @Override
    public void deleteById(Integer id) throws InvocationTargetException, IllegalAccessException {
        Optional<T> optional = genericRepository.findById(id);
        if(optional.isPresent()){
            T entity = optional.get();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaUpdate<T> deletePedidos = cb.createCriteriaUpdate((Class<T>) entity.getClass());
            Root<T> root = deletePedidos.from((Class<T>) entity.getClass());
            // Se ejecutan los set en BBDD de los campos no nulos
            HashMap<String, Object> objectToMap = getNombreMetodoMapAll(entity);
            Iterator<String> it = objectToMap.keySet().iterator();
            while (it.hasNext()){
                String clave = it.next();
                if(clave.equals("fechaBaja")){
                    deletePedidos.set(root.get(clave),new Date(System.currentTimeMillis()));
                }
            }

            // Se obtiene el Id del objeto
            Field[] field = entity.getClass().getDeclaredFields();
            Object idClassValue = null;
            for(Field f : field){
                idClassValue = runOneGetById(f,entity);
                if(idClassValue != null){
                    deletePedidos.where(cb.equal(root.get(f.getName()), idClassValue));
                    break;
                }
            }
            entityManager.createQuery(deletePedidos).executeUpdate();
        }
    }

    /**
     * Método que asocia el nombre del atributo con el valor de su metodo get asociado
     * @param object
     * @return HashMap<String,Object>
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */

    public HashMap<String, Object> getNombreMetodoMapAll(Object object) throws InvocationTargetException, IllegalAccessException {
        HashMap<String, Object> objectToMap = new HashMap<>();
        Field[] field = object.getClass().getDeclaredFields();
        Object result;
        for(Field f : field){
            result = runGetter(f,object);
            objectToMap.put(f.getName(), result);
        }
        return objectToMap;
    }


    public Object runOneGetById(Field field, Object o) throws InvocationTargetException, IllegalAccessException {
        String idFind = null;
        Annotation[] as = field.getAnnotations();
        for(Annotation anot : as){
            if(anot.annotationType() == Id.class){
                idFind = field.getName();
            }
        }

        for(Method method : o.getClass().getMethods()){
            if (((method.getName().startsWith("get")) && (method.getName().length() == (idFind.length() + 3)))
                    && method.getName().toLowerCase().endsWith(idFind.toLowerCase())
                    && method.getName().toLowerCase().contains(idFind.toLowerCase()))
            {
                        return method.invoke(o);
            }
        }
        return null;
    }

    public Object runGetter(Field field, Object  o) throws InvocationTargetException, IllegalAccessException {
        for(Method method : o.getClass().getMethods()){
            if (((method.getName().startsWith("get")) && (method.getName().length() == (field.getName().length() + 3)))
                    && method.getName().toLowerCase().endsWith(field.getName().toLowerCase())
                    && method.getName().toLowerCase().contains(field.getName().toLowerCase())) {
                        return method.invoke(o);
            }
        }
        return null;
    }
}
