package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.mantenimiento.CtLineasNegocio;
import es.futurespace.intranet.entity.proyectos.PrOfertas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.migracion.LineaNegocioMigracionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.enums.ErroresEnum.LN_DOESNT_EXIST;


/**
 * Servicio utilizado para la migración de la tabla CT_LINEAS_NEGOCIO al dataverso.
 * Maneja las operaciones CRUD básicas de líneas de negocio.
 */
@Service
public class LineaNegocioMigracionServiceImpl implements LineaNegocioMigracionService {

    private final LineaNegocioMigracionRepository repository;
    //mapper utilizado para facilitar las operaciones patch
    private final ObjectMapper objectMapper;

    // los campos ignorados se repiten en varios de los endpoints, utilizo una constante para reducir el código
    private static final String[] CAMPOS_IGNORADOS = {
            "idLineaNegocio", "fechaAlta", "idCiaUsuarioAlta", "fechaModi", "idCiaUsuarioModi"
    };

    @Autowired
    public LineaNegocioMigracionServiceImpl(LineaNegocioMigracionRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Busca multiples líneas de negocio
     * @return una lista con todas las líneas de negocio
     */
    @Override
    public List<CtLineasNegocio> findAll() {
        return repository.findAll();
    }

    @Override
    public List<CtLineasNegocio> findByFecha(Date fechaModi, Date fechaAlta) {
        if (fechaModi != null && fechaAlta != null) {
            return repository.findByFechaModiAfterAndFechaAltaAfter(fechaModi, fechaAlta);
        } else if (fechaModi != null) {
            return repository.findByFechaModiAfter(fechaModi);
        } else if (fechaAlta != null) {
            return repository.findByFechaAltaAfter(fechaAlta);
        } else {
            return repository.findAll();
        }
    }

    @Override
    public List<CtLineasNegocio> findByUnidadEjecucion(Integer unidadEjecucionId) {
        return repository.findByIdUnidadEjecucion(unidadEjecucionId);
    }

    /**
     * Crea una nueva línea de negocio
     * @param entity la nueva linea
     * @param idUsuarioCreate el usuario que ha realizado la petición
     * @return la nueva línea de negocio tras ser creada
     */
    @Override
    public CtLineasNegocio create(CtLineasNegocio entity, Integer idUsuarioCreate) {
        CtLineasNegocio nuevaLinea = new CtLineasNegocio();

        // esta es una manera sencilla de ignorar los campos relacionados con creación y modificación de registros
        BeanUtils.copyProperties(entity, nuevaLinea, CAMPOS_IGNORADOS);

        nuevaLinea.setIdCiaUsuarioAlta(idUsuarioCreate);
        nuevaLinea.setFechaAlta(new Date());
        return repository.save(nuevaLinea);
    }

    /**
     * Busca una Línea de negocio a partir de su id
     * @param id el id de la linea de negocio
     * @return la línea de negocio encontrada
     * @throws IntranetException en caso de no encontrarse la línea de negocio
     */
    @Override
    public CtLineasNegocio findById(Integer id) throws IntranetException {
        return repository.findById(id).orElseThrow(()-> new IntranetException(LN_DOESNT_EXIST));
    }

    @Override
    public  List<CtLineasNegocio> findByFechaAltaAndIdCiaUsuarioAlta(Date fechaAlta, Integer idCiaUsuarioAlta){
        return this.repository.findByFechaAltaAndIdCiaUsuarioAlta(fechaAlta, idCiaUsuarioAlta);
    }


    /**
     * Actualiza los datos de una línea de negocio
     * @param id el id de la línea de negocio que se va a modificar
     * @param entity los nuevos datos para la línea de negocio
     * @param idUsuarioMod el usuario que ha lanzado la petición
     * @return la línea de negocio después de recibir los cambios
     * @throws IntranetException en caso de que no se encuentre la línea de negocio a partir del id
     */
    @Override
    public CtLineasNegocio update(Integer id, CtLineasNegocio entity, Integer idUsuarioMod) throws IntranetException {
        CtLineasNegocio oldLinea = repository.findById(id).orElseThrow(()-> new IntranetException(LN_DOESNT_EXIST));

        // Copia todos los campos de la nueva línea de negocio a la antigua
        // evita copiar tanto el id como los campos relacionados con la creación
        BeanUtils.copyProperties(entity, oldLinea, CAMPOS_IGNORADOS);

        //establece la informacion de modificación de la línea de negocio
        oldLinea.setIdCiaUsuarioModi(idUsuarioMod);
        oldLinea.setFechaModi(new Date());

        return repository.save(oldLinea);
    }

    /**
     * Permite actualizaciones parciales del recurso
     * @param id el id del recurso que vamos a actualizar
     * @param updates los cambios a realizar sobre la línea de negocio
     * @param idUsuarioMod el usuario que ha realizado la petición
     * @return la línea de negocio tras recibir los cambios
     * @throws IntranetException en caso de que no se encuentre la línea de negocio
     * @throws JsonMappingException en caso de que se pida modificar un campo que no existe
     */
    @Override
    public CtLineasNegocio patch(Integer id, Map<String, Object> updates, Integer idUsuarioMod) throws IntranetException, JsonMappingException {
        CtLineasNegocio oldLinea = repository.findById(id).orElseThrow(()-> new IntranetException(LN_DOESNT_EXIST));

        // Aplicar cambios en los campos permitidos
        for (String campo : CAMPOS_IGNORADOS) {
            updates.remove(campo);
        }
        objectMapper.updateValue(oldLinea, updates);

        //establece la información de modificación de la línea de negocio
        oldLinea.setIdCiaUsuarioModi(idUsuarioMod);
        oldLinea.setFechaModi(new Date());

        return repository.save(oldLinea);
    }

    /**
     *
     * @param idModi
     * @param id
     * @param fecha
     * @param ejecucion
     * @return la lista de elementos modificados
     * @throws IntranetException
     */
    @Transactional
    @Override
    public List<CtLineasNegocio> updateByIdAndFecha(@Param("idModi") Integer idModi, @Param("id") Integer id, @Param("fecha") Date fecha, @Param("ejecucion") CtLineasNegocio ejecucion) throws IntranetException {
        Date fechaModi = new Date();
        Integer filas = this.repository.updateByIdAndFecha(idModi,id,fecha, fechaModi, ejecucion);
        if(filas == 0) throw new IntranetException("No se han encontrado ofertas");
        return this.repository.findByFechaAltaAndIdCiaUsuarioAlta(fecha, id);
    }
}
