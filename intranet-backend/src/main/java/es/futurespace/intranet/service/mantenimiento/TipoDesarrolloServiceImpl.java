package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoDesarrolloRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class TipoDesarrolloServiceImpl implements TipoDesarrolloService {

    private final AuthenticationFacade principal;
    private final TipoDesarrolloRepository tipoDesarrolloRepository;

    TipoDesarrolloServiceImpl(TipoDesarrolloRepository tipoDesarrolloRepository, AuthenticationFacade principal) {
        this.tipoDesarrolloRepository = tipoDesarrolloRepository;
        this.principal = principal;
    }

    /**
     * Devuelve una lista con todos los tipos de desarrollo
     *
     * @return List<CtTiposDesarrollo> Lista con todos los tipos de desarrollo
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrollo() {
        return tipoDesarrolloRepository.findAll();
    }

    /**
     * Devuelve una lista con todos los tipos de desarrollo activos
     *
     * @return List<CtTiposDesarrollo> Lista con los tipos de desarrollo con el campo fechaBaja!=null
     */
    @Override
    public List<CtTiposDesarrollo> getAllTipoDesarrolloFiltereActive() {
        return tipoDesarrolloRepository.findAllFilterActives();
    }

    /**
     * Devuelve el tipo de desarrollo con el idTipoDesarrollo asociado
     *
     * @param idTipoDesarrollo Id del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el idTipoDesarrollo asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloById(Integer idTipoDesarrollo) throws IntranetException {
        return tipoDesarrolloRepository.findById(idTipoDesarrollo)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
    }

    /**
     * Devuelve el tipo de desarrollo con el nombre asociado
     *
     * @param nombre Nombre del tipo de desarrollo a buscar
     * @return CtTiposDesarrollo Objeto tipo de desarrollo encontrado con el nombre asociado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo getTipoDesarrolloByName(String nombre) throws IntranetException {
        return tipoDesarrolloRepository.findByNombre(nombre)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
    }

    /**
     * Crea un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @param tipoDesarrollo objeto tipo de desarrollo a crear
     * @return CtTiposDesarrollo objeto tipo de desarrollo creado
     * @throws IntranetException TIPO_DESARROLLO_ALREADY_EXIST, NAME_NULL
     */
    @Override
    public CtTiposDesarrollo createTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        if (tipoDesarrolloRepository.existsByNombre(tipoDesarrollo.getNombre())) {
            throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST);
        }
        tipoDesarrollo.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return tipoDesarrolloRepository.save(tipoDesarrollo);
    }

    @Override
    public CtTiposDesarrollo activarTipoDesarrollo(CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(tipoDesarrollo.getIdTipoDesarrollo())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
        oldTipoDesarrollo.setIdCiaUsuarioBaja(null);
        oldTipoDesarrollo.setFechaBaja(null);
        oldTipoDesarrollo.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return tipoDesarrolloRepository.save(oldTipoDesarrollo);
    }

    /**
     *  El objetivo de este método es actualizar un registro existente en la base de datos correspondiente a un tipo de
     *  desarrollo (CtTiposDesarrollo). El método maneja la verificación de la existencia del registro
     *  y la posible duplicación de nombres, y utiliza excepciones personalizadas para gestionar errores.
     *
     * @param tipoDesarrollo Objeto asociado a un tipo de desarrollo
     * @return CtTiposDesarrollo Objeto tipo de desarrollo actualizado
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, TIPO_DESARROLLO_ALREADY_EXIST
     */

    @Override
    public CtTiposDesarrollo updateTipoDesarrollo (CtTiposDesarrollo tipoDesarrollo) throws IntranetException {
        CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(tipoDesarrollo.getIdTipoDesarrollo())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));

        if (tipoDesarrolloRepository.existsByNombreAndDifferentId(tipoDesarrollo.getNombre(), tipoDesarrollo.getIdTipoDesarrollo())) {
            throw new IntranetException(ErroresEnum.TIPO_DESARROLLO_ALREADY_EXIST);
        }

        PropertyUtils.copyNonNullProperties(tipoDesarrollo, oldTipoDesarrollo);
        oldTipoDesarrollo.setIdCiaUsuarioModi(principal.getLoggedIdCia());

        return tipoDesarrolloRepository.save(oldTipoDesarrollo);
    }

    /**
     * Da de baja un tipo de desarrollo con el tipoDesarrollo de entrada
     *
     * @return CtTiposDesarrollo Objeto tipo de desarrollo con fecha de baja actualizada
     * @throws IntranetException TIPO_DESARROLLO_NOT_FOUND, ID_TIPO_DESARROLLO_NULL
     */
    @Override
    public CtTiposDesarrollo bajaTipoDesarrollo(Integer idTipoDesarrollo) throws IntranetException {
        CtTiposDesarrollo oldTipoDesarrollo = tipoDesarrolloRepository.findById(idTipoDesarrollo)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_DESARROLLO_NOT_FOUND));
        oldTipoDesarrollo.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        oldTipoDesarrollo.setFechaBaja(new Date(System.currentTimeMillis()));
        return tipoDesarrolloRepository.save(oldTipoDesarrollo);
    }

    // Tipo de desarrollo registrados a partir de una fecha de alta o de modificación
    @Override
    public Page<CtTiposDesarrollo> findByFechaAltaDesdeOrFechaModiDesde(LocalDateTime fecha, Pageable pageable) {
        return tipoDesarrolloRepository.findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(fecha, fecha, pageable);
    }
}
