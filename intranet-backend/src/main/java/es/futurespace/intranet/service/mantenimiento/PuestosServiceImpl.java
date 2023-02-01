package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

/**
 * Clase que implementa interfaz PuestosService para la gestion de operaciones relativas a Puestos
 */
@Service
public class PuestosServiceImpl implements PuestosService {

    private static final Logger log = FsLogManager.getLogger(PuestosServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    private final PuestosRepository puestosRepository;

    @Autowired
    public PuestosServiceImpl(PuestosRepository puestosRepository) {
        this.puestosRepository = puestosRepository;

    }

    /**
     * Metodo que obtiene una lista con todos los puestos de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de CtPuestos
     */
    @Override
    public List<CtPuestos> getAllPuestos(String userLoggedIn) {
        return puestosRepository.findAll();
    }

    /**
     * Metodo para dar de alta un nuevo puesto
     *
     * @param puestos      Puesto que se va a insertar en Base de Datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto que se da de alta
     * @throws Exception en el caso de que no se pueda dar de alta (nombre o costeHora nulos, o ya
     *                   exista el puesto)
     */
    @Override
    public CtPuestos createPuestos(CtPuestos puestos, String userLoggedIn) throws Exception {
        try {
            log.debug(LOG_DEBUG_IN, userLoggedIn, puestos);

            if (puestosRepository.existsCtPuestosByNombre(puestos.getNombre())) {
                log.error(LogConstants.LOG_PUESTO_EXIST, userLoggedIn, puestos.getNombre(), puestos.getIdPuesto(), IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
            }
            puestos.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

            return puestosRepository.save(puestos);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para actualizar un Puesto
     *
     * @param puestos      Puesto modificado para actualizar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre o costeHora nulos, o ya
     *                   exista la nombre)
     */
    @Override
    public CtPuestos updatePuestos(CtPuestos puestos, String userLoggedIn) throws Exception {
        try {
            log.debug(LOG_DEBUG_IN, userLoggedIn, puestos);
            Optional<CtPuestos> result = puestosRepository.findById(puestos.getIdPuesto());

            if (!result.isPresent()) {
                throw new IntranetException(ErroresEnum.PUESTO_NOT_FOUND_TO_UPDATE);
            }

            Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
            puestos.setIdCiaUsuarioModi(usuarioModificacion);
            log.debug(LogConstants.LOG_IDCIA_MODIF, userLoggedIn, puestos.getIdCiaUsuarioModi());

            return puestosRepository.save(puestos);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }

    /**
     * Metodo para dar de baja de manera logica un Puesto
     *
     * @param idPuesto     id del puesto al que se quiere dar de baja
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un puesto porque no exista
     */
    @Override
    public CtPuestos bajaPuestos(Integer idPuesto, String userLoggedIn) throws Exception {

        CtPuestos puestos = puestosRepository.findById(idPuesto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND));

        puestos.setFechaBaja(new Date(System.currentTimeMillis()));
        puestos.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
        puestos.setConRentabilidad(false);

        return puestosRepository.save(puestos);
    }

    /**
     * Metodo para activar un Puesto
     *
     * @param puestos      Puesto modificado para activar en Base de datos
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return el puesto activado
     * @throws Exception en el caso de que no se pueda activar (nombre o costeHora nulos, o ya
     *                   exista la nombre)
     */
    @Override
    public CtPuestos activarPuestos(CtPuestos puestos, String userLoggedIn) throws IntranetException {

        CtPuestos oldPuestos = puestosRepository.findById(puestos.getIdPuesto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND));

        //Actualizamos fecha de baja
        oldPuestos.setFechaBaja(null);
        oldPuestos.setIdCiaUsuarioBaja(null);
        oldPuestos.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());


        return puestosRepository.save(oldPuestos);
    }

    /**
     * Metodo para recuperar todos los puestos activos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return listado de objetos Ctpuestos con los puestos activos
     */
    @Override
    public List<CtPuestos> getPuestosActivosList(String userLoggedIn) {
        try {
            List<CtPuestos> puestosActiveList = puestosRepository.searchActives();
            log.debug(LogConstants.LOG_EJECUACION_SIZE, userLoggedIn, puestosActiveList.size());
            return puestosActiveList;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            errorLog.error(ERROR_LOG, userLoggedIn, Utilities.printStackTrace(e));
            throw e;
        }
    }


}
