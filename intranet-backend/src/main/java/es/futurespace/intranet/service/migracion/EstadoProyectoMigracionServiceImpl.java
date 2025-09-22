package es.futurespace.intranet.service.migracion;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.migracion.EstadoProyectoMigracionRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static es.futurespace.intranet.utils.enums.ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND;

/**
 * Servicio utilizado para la migración de la tabla CT_ESTADOS_PROYECTO al dataverso.
 * Maneja las operaciones CRUD básicas de estados de proyecto.
 */
@Service
public class EstadoProyectoMigracionServiceImpl implements  EstadoProyectoMigracionService {

    private final EstadoProyectoMigracionRepository repository;
    //mapper utilizado para facilitar las operaciones patch
    private final ObjectMapper objectMapper;

    // los campos ignorados se repiten en varios de los endpoints, utilizo una constante para reducir el código
    private static final String[] CAMPOS_IGNORADOS = {
            "idEstadoProyecto", "fechaAlta", "idCiaUsuarioAlta", "fechaModi", "idCiaUsuarioModi"
    };

    @Autowired
    public EstadoProyectoMigracionServiceImpl(EstadoProyectoMigracionRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Busca multiples estados de proyecto, si no se establecen parámetros, devuelve todos los registros.
     *
     * @param fechaModificacion   la fecha de modificación a partir de la que se muestran los registros
     * @param fechaAlta la fecha de creación a partir de la que se muestran los registros.
     * @return Una lista con los estados de proyecto que cumplen los filtros establecidos.
     */
    @Override
    public List<CtEstadosProyecto> findAll(Date fechaModificacion, Date fechaAlta) {
        if (fechaModificacion != null && fechaAlta != null) {
            return repository.findByFechaModiAfterAndFechaAltaAfter(fechaModificacion, fechaAlta);
        } else if (fechaModificacion != null) {
            return repository.findByFechaModiAfter(fechaModificacion);
        } else if (fechaAlta != null) {
            return repository.findByFechaAltaAfter(fechaAlta);
        } else {
            return repository.findAll();
        }
    }

    /**
     * Busca un solo registro con un idEstadoProyecto específico
     * @param id el valor del IdEstadoProyecto buscado
     * @return el estado de proyecto encontrado
     * @throws IntranetException en caso de que no se encuentre el estado de proyecto
     */
    @Override
    public CtEstadosProyecto findById(Integer id) throws IntranetException {
        return repository.findById(id).orElseThrow(()-> new IntranetException(ESTADOS_PROYECTO_NOT_FOUND));
    }

    /**
     * Actualiza los datos de un estado de proyecto, reemplazando el registro por completo.
     * @param id el idEstadoProyecto del estado modificado
     * @param estadoProyecto el nuevo valor del estado de proyecto
     * @param idUsuarioMod el idCia del usuario que ha realizado la modificación
     * @return El estado de proyecto tras ser actualizado
     * @throws IntranetException en caso de que no se encuentre el estado de proyecto con el id pedido
     */
    @Override
    public CtEstadosProyecto update(Integer id, CtEstadosProyecto estadoProyecto, Integer idUsuarioMod) throws IntranetException {
        CtEstadosProyecto oldEstado =  repository.findById(id).orElseThrow(()-> new IntranetException(ESTADOS_PROYECTO_NOT_FOUND));

        // Copia todos los campos del estado de proyecto nuevo al antiguo
        // evita copiar tanto el id como los campos relacionados con el alta del empleado
        BeanUtils.copyProperties(estadoProyecto, oldEstado, CAMPOS_IGNORADOS);

        //establece la informacion de modificacion del estado de proyecto
        oldEstado.setIdCiaUsuarioModi(idUsuarioMod);
        oldEstado.setFechaModi(LocalDateTime.now());

        return repository.save(oldEstado);
    }

    /**
     * Crea un nuevo estado de proyecto
     * @param estadoProyecto el nuevo estado
     * @param idUsuarioCreate el idCia del usuario que ha realizado el cambio
     * @return el nuevo usuario
     */
    @Override
    public CtEstadosProyecto create(CtEstadosProyecto estadoProyecto, Integer idUsuarioCreate) {
        CtEstadosProyecto nuevoEstado = new CtEstadosProyecto();

        // esta es una manera sencilla de ignorar los campos relacionados con creación y modificación de registros
        BeanUtils.copyProperties(estadoProyecto, nuevoEstado, CAMPOS_IGNORADOS);

        nuevoEstado.setIdCiaUsuarioAlta(idUsuarioCreate);
        nuevoEstado.setFechaAlta(LocalDateTime.now());
        return repository.save(nuevoEstado);
    }

    /**
     * Modifica un estado de proyecto, permitiendo modificaciones parciales.
     * @param id el id del estado de proyecto que va a ser modificado
     * @param updates los cambios que se van a realizar en el estado
     * @param idUsuarioMod el usuario que ha realizado el cambio
     * @return el estado de proyecto tras recibir los cambios
     * @throws IntranetException en caso de que no se encuentre el estado de proyecto a partir del id
     * @throws JsonMappingException en caso de que se envíen cambios sobre campos que no existen
     */
    @Override
    public CtEstadosProyecto patch(Integer id, Map<String, Object> updates, Integer idUsuarioMod) throws IntranetException, JsonMappingException {

        CtEstadosProyecto oldEstado = repository.findById(id).orElseThrow(()-> new IntranetException(ESTADOS_PROYECTO_NOT_FOUND));

        // Aplicar cambios en los campos permitidos
        for (String campo : CAMPOS_IGNORADOS) {
            updates.remove(campo);
        }
        objectMapper.updateValue(oldEstado, updates);

        //establece la informacion de modificacion del estado de proyecto
        oldEstado.setIdCiaUsuarioModi(idUsuarioMod);
        oldEstado.setFechaModi(LocalDateTime.now());

        return repository.save(oldEstado);
    }
}
