package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.security.IAuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TiposProyectoServiceImpl implements TiposProyectoService {

    private final IAuthenticationFacade principal;

    private final TipoProyectoRepository tipoProyectoRepository;

    @Autowired
    public TiposProyectoServiceImpl(TipoProyectoRepository tipoProyectoRepository, IAuthenticationFacade principal) {
        this.tipoProyectoRepository = tipoProyectoRepository;
        this.principal = principal;
    }

    /**
     * Método que obtiene una lista con todos los tipos de proyecto de la Base de Datos
     *
     * @return la lista de tipos de proyectos
     */
    @Override
    public List<CtTiposProyecto> getAllTipoProyectos(boolean soloActivos) {
        return soloActivos ? tipoProyectoRepository.findAllWhereFechaBajaIsNull() : tipoProyectoRepository.findAll()
    }

    /**
     * Método que obtiene un tipos de proyecto en función del id pasado por parámetro
     *
     * @param idTipoProyecto id del tipos de proyecto que se quiere obtener
     * @return el tipos de proyecto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el tipos de proyecto
     */
    @Override
    public CtTiposProyecto getTipoProyectos(Integer idTipoProyecto) throws IntranetException {
        return tipoProyectoRepository.findById(idTipoProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND));
    }

    /**
     * Método para dar de alta un nuevo tipos de proyecto
     *
     * @param ctTiposProyecto tipos de proyecto que se va a insertar en Base de Datos
     * @param userLoggedIn    usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre nulo, o ya
     *                           exista el tipos de proyecto)
     */
    @Override
    public CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException {
        // TODO: Cambiar error por uno propio para los tipos de proyecto
        if (tipoProyectoRepository.existsByNombre(ctTiposProyecto.getNombre())) {
            throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_ALREADY_EXISTS);
        }
        ctTiposProyecto.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return tipoProyectoRepository.save(ctTiposProyecto);
    }

    /**
     * Método para actualizar un tipos de proyecto
     *
     * @param ctTiposProyecto tipos de proyecto modificado para actualizar en Base de datos
     * @param userLoggedIn    usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre  o ya
     *                           existe el nombre)
     */
    @Override
    public CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto, String userLoggedIn) throws IntranetException {

        log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, ctTiposProyecto);
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
        int idTipoProyecto = ctTiposProyecto.getIdTipoProyecto();
        String nombre = ctTiposProyecto.getNombre();
        CtTiposProyecto result = tipoProyectoOnStartupCache.getTipoProyectoById(idTipoProyecto);
        // If the project doesnt exists we throw an exception
        if (result == null) {
            throw new IntranetException(ErroresEnum.PROJECT_NOT_FOUND_TO_UPDATE);
        }
        //If there is a project type with the same name already, we throw an exception
        CtTiposProyecto ctTiposProyectoAux = tipoProyectoOnStartupCache.getTipoProyectoByNombre(nombre);
        if (ctTiposProyectoAux != null && ctTiposProyectoAux.getFechaBaja() == null) {
            log.error(LogConstants.LOG_TPROYECTO_EXIST,
                    userLoggedIn, nombre, ctTiposProyecto.getIdTipoProyecto(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
        }
        //Validation of the name
        validateNombre(nombre, userLoggedIn);
        validateNombreExists(tipoProyectoOnStartupCache, idTipoProyecto, nombre, userLoggedIn);
        log.debug(LogConstants.LOG_TPROYECTO_UPDATE, userLoggedIn, ctTiposProyecto.getIdTipoProyecto());

        // We set the id cia of the user who modified this type
        Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
        ctTiposProyecto.setIdCiaUsuarioModi(usuarioModificacion);
        //We save the modified type
        tipoProyectoRepository.updateTipoProyecto(
                ctTiposProyecto.getIdTipoProyecto(),
                ctTiposProyecto.getNombre(),
                ctTiposProyecto.getIdCiaUsuarioModi()
        );
        log.debug(LogConstants.LOG_TPROYECTO2, userLoggedIn, ctTiposProyecto);

        // We reset the cacha to have the modified
        tipoProyectoOnStartupCache.reconfigure();

        return tipoProyectoOnStartupCache.getTipoProyectoById(ctTiposProyecto.getIdTipoProyecto());

    }

    /**
     * Método para dar de baja un tipo de proyecto
     *
     * @param idTipoProyecto id del tipo de proyecto al que se quiere dar de baja
     * @param userLoggedIn   usuario persistido en sesión (usuario logeado)
     * @return el tipo de proyecto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un tipo de proyecto porque no exista
     */
    @Override
    public CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto, String userLoggedIn) throws IntranetException {
        TipoProyectoOnStartupCache tipoProyectoOnStartupCache = TipoProyectoOnStartupCache.getInstance();
        CtTiposProyecto ctTiposProyecto = tipoProyectoOnStartupCache.getTipoProyectoById(idTipoProyecto);
        if (ctTiposProyecto == null) {
            log.error(LogConstants.LOG_TPROYECTO_TRY_BAJA,
                    userLoggedIn, idTipoProyecto, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND);
        }
        log.debug(LogConstants.LOG_TPROYECTO_BAJA, userLoggedIn, idTipoProyecto);


        ctTiposProyecto.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
        ctTiposProyecto.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
        tipoProyectoRepository.dischargeTipoProyecto(
                ctTiposProyecto.getIdTipoProyecto(),
                ctTiposProyecto.getFechaBaja(),
                ctTiposProyecto.getIdCiaUsuarioBaja()
        );
        log.debug(LogConstants.LOG_TPROYECTO_BAJA_MOD,
                userLoggedIn, idTipoProyecto, ctTiposProyecto.getIdCiaUsuarioModi());
        tipoProyectoOnStartupCache.reconfigure();

        return ctTiposProyecto;

    }

    /**
     * Método para validar que la nombre de un tipo de proyecto no sea nulo
     *
     * @param nombre       nombre de un tipo de proyecto
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre es nulo
     */
    private void validateNombre(String nombre, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_NOMBRE_VALID, userLoggedIn, nombre);
        if (nombre == null) {
            log.error(LogConstants.LOG_NOMBRE_NOT_ESPECIFICADO, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_NOMBRE_NULL);
        } else if (nombre.length() > 50) {
            log.error(LogConstants.LOG_NOMBRE_MORE_EXT, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
        }
    }


    /**
     * Método para validar que el id de un tipo de proyecto no sea nulo
     *
     * @param idTipoProyecto id del tipo de proyecto
     * @param userLoggedIn   usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el id no existe
     */
    private void validateId(Integer idTipoProyecto, String userLoggedIn) throws IntranetException {
        log.debug(LogConstants.LOG_ID_VALID, userLoggedIn, idTipoProyecto);
        if (idTipoProyecto == null || idTipoProyecto < 0) {
            log.error(LogConstants.LOG_ID_NOT_NULL, userLoggedIn,
                    IntranetInvalidParamException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ID_PROJECT_TYPE);
        }
    }

    /**
     * Método para validar si el nombre de un tipo de proyecto que se va a modificar ya existe en un tipo de proyecto no dado de baja
     *
     * @param tipoProyectosCache lista con todos los tipos de proyectos en caché
     * @param idTipoProyecto     id del tipo de proyecto
     * @param nombre             nombre del tipo de proyecto
     * @param userLoggedIn       usuario persistido en sesión (usuario logeado)
     * @throws IntranetException si el nombre ya existe
     */
    private void validateNombreExists(TipoProyectoOnStartupCache tipoProyectosCache, int idTipoProyecto, String nombre,
                                      String userLoggedIn) throws IntranetException {
        CtTiposProyecto ctTiposProyecto = tipoProyectosCache.getTipoProyectoByNombre(nombre);
        if (ctTiposProyecto != null && nombreExists(ctTiposProyecto, nombre, idTipoProyecto)) {
            log.error(LogConstants.LOG_TPROYECTO_EXIST,
                    userLoggedIn, nombre, idTipoProyecto, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
        }
    }

    /**
     * Método que define si una nombre es válida
     *
     * @param ctTiposProyecto el tipo de proyecto que se quiere comprobar
     * @param nombre          el nuevo del tipo de proyecto
     * @param idTipoProyecto  id del tipo de proyecto
     * @return true si el nombre existe para un tipo de proyecto no dado de baja
     */
    private static boolean nombreExists(CtTiposProyecto ctTiposProyecto, String nombre, int idTipoProyecto) {
        return ctTiposProyecto.getNombre().equals(nombre) && ctTiposProyecto.getFechaBaja() == null &&
                !ctTiposProyecto.getIdTipoProyecto().equals(idTipoProyecto);
    }

}
