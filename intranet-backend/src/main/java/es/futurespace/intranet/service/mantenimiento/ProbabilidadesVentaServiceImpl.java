package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtProbabilidadesVenta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.ProbabilidadesVentaRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.*;

@Service
public class ProbabilidadesVentaServiceImpl implements ProbabilidadesVentaService {
    @Autowired
    private ProbabilidadesVentaRepository probabilidadesVentaRepository;

    private static final Logger log = FsLogManager.getLogger(ProbabilidadesVentaServiceImpl.class);
    private static final Logger errorLog = FsLogManager.getErrorLog();

    /**
     * Método que obtiene una lista con todos los tipos de proyecto de la Base de Datos
     *
     * @param userLoggedIn usuario persistido en sesión (usuario logeado)
     * @return la lista de tipos de proyectos
     */
    @Override
    public List<CtProbabilidadesVenta> getAllProbabilidadesVenta(String userLoggedIn, boolean soloActivos) {
        if(soloActivos){
            return probabilidadesVentaRepository.findCtProbabilidadesVentaByFechaBajaIsNull();
        }else{
            return probabilidadesVentaRepository.findAll();
        }
    }

    /**
     * Método que obtiene un tipos de proyecto en función del id pasado por parámetro
     *
     * @param idProbabilidadesVenta id del tipos de proyecto que se quiere obtener
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que coincide con el id pasado por parámetro
     * @throws IntranetException si no encuentra el tipos de proyecto
     */
    @Override
    public CtProbabilidadesVenta getProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException {
        return probabilidadesVentaRepository.findById(idProbabilidadesVenta)
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND));
    }

    /**
     * Método para dar de alta un nuevo tipos de proyecto
     *
     * @param ctProbabilidadesVenta
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre nulo, o ya
     *                           exista el tipos de proyecto)
     */
    @Override
    public CtProbabilidadesVenta createProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {
        if (probabilidadesVentaRepository.existsByProbabilidad(ctProbabilidadesVenta.getProbabilidad())) {
            throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS);
        }
        //We add the id of the user and a dummy date, to let the new register be inserted
        ctProbabilidadesVenta.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

        // we save the new type in the repository and reconfigure the cache to have the new type in it
        return probabilidadesVentaRepository.save(ctProbabilidadesVenta);
    }

    /**
     * Método para actualizar un tipos de proyecto
     *
     * @param ctProbabilidadesVenta tipos de proyecto modificado para actualizar en Base de datos
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre  o ya
     *                           existe el nombre)
     */
    @Override
    public CtProbabilidadesVenta updateProbabilidadesVenta(String userLoggedIn, CtProbabilidadesVenta ctProbabilidadesVenta) throws IntranetException {
        CtProbabilidadesVenta oldProbabilidadesVenta = probabilidadesVentaRepository.findById(ctProbabilidadesVenta.getIdProbabilidadesVenta())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND));

        if (probabilidadesVentaRepository.existsByProbabilidad(ctProbabilidadesVenta.getIdProbabilidadesVenta())) {
            throw new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_ALREADY_EXISTS);
        }

        oldProbabilidadesVenta.setProbabilidad(ctProbabilidadesVenta.getProbabilidad());

        // We set the id cia of the user who modified this type
        Integer usuarioModificacion = SecurityUtils.getCurrentUserUidCia();
        oldProbabilidadesVenta.setIdCiaUsuarioModi(usuarioModificacion);

        return probabilidadesVentaRepository.save(oldProbabilidadesVenta);
    }

    /**
     * Método para activar un tipos de proyecto
     *
     * @param ctProbabilidadesVenta tipos de proyecto modificado para activar en Base de datos
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipos de proyecto activado
     * @throws IntranetException en el caso de que no se pueda activar (nombre  o ya
     *                           existe el nombre)
     */
    @Override
    public CtProbabilidadesVenta activarProbabilidadesVenta(CtProbabilidadesVenta ctProbabilidadesVenta, String userLoggedIn) throws IntranetException {
        CtProbabilidadesVenta oldCtProbabilidadesVenta = probabilidadesVentaRepository.findById(ctProbabilidadesVenta.getIdProbabilidadesVenta())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND));

        oldCtProbabilidadesVenta.setFechaBaja(null);
        oldCtProbabilidadesVenta.setIdCiaUsuarioBaja(null);

        return probabilidadesVentaRepository.save(oldCtProbabilidadesVenta);
    }

    /**
     * Método para dar de baja un tipo de proyecto
     *
     * @param idProbabilidadesVenta id del tipo de proyecto al que se quiere dar de baja
     * @param userLoggedIn          usuario persistido en sesión (usuario logeado)
     * @return el tipo de proyecto dado de baja
     */
    @Override
    public CtProbabilidadesVenta bajaProbabilidadesVenta(String userLoggedIn, Integer idProbabilidadesVenta) throws IntranetException {
        CtProbabilidadesVenta oldCtProbabilidadesVenta = probabilidadesVentaRepository.findById(idProbabilidadesVenta)
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROBABILIDAD_VENTAS_NOT_FOUND));

        oldCtProbabilidadesVenta.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
        oldCtProbabilidadesVenta.setFechaBaja(new Date(System.currentTimeMillis()));

        return probabilidadesVentaRepository.save(oldCtProbabilidadesVenta);
    }

}
