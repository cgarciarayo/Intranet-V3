package es.futurespace.intranet.service.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TipoProyectoRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TiposProyectoServiceImpl implements TiposProyectoService {

    private final AuthenticationFacade principal;

    private final TipoProyectoRepository tipoProyectoRepository;

    public TiposProyectoServiceImpl(TipoProyectoRepository tipoProyectoRepository, AuthenticationFacade principal) {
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
        return soloActivos ? tipoProyectoRepository.findAllWhereFechaBajaIsNull() : tipoProyectoRepository.findAll();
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
     * @return el tipos de proyecto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre nulo, o ya
     *                           exista el tipos de proyecto)
     */
    @Override
    public CtTiposProyecto createTipoProyectos(CtTiposProyecto ctTiposProyecto) throws IntranetException {
        if (tipoProyectoRepository.existsByNombre(ctTiposProyecto.getNombre())) {
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
        }
        ctTiposProyecto.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return tipoProyectoRepository.save(ctTiposProyecto);
    }

    /**
     * Método para actualizar un tipos de proyecto
     *
     * @param ctTiposProyecto tipos de proyecto modificado para actualizar en Base de datos
     * @return el tipos de proyecto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre  o ya
     *                           existe el nombre)
     */
    @Override
    public CtTiposProyecto updateTipoProyectos(CtTiposProyecto ctTiposProyecto) throws IntranetException {
        CtTiposProyecto oldTipoProyecto = tipoProyectoRepository.findById(ctTiposProyecto.getIdTipoProyecto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND));

        if (tipoProyectoRepository.existsByNombreAndDifferentId(ctTiposProyecto.getNombre(), ctTiposProyecto.getIdTipoProyecto())) {
            throw new IntranetException(ErroresEnum.PROJECT_TYPE_ALREADY_EXISTS);
        }

        PropertyUtils.copyNonNullProperties(ctTiposProyecto, oldTipoProyecto);
        oldTipoProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());

        return tipoProyectoRepository.save(oldTipoProyecto);
    }

    /**
     * Método para dar de baja un tipo de proyecto
     *
     * @param idTipoProyecto id del tipo de proyecto al que se quiere dar de baja
     * @return el tipo de proyecto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un tipo de proyecto porque no exista
     */
    @Override
    public CtTiposProyecto bajaTipoProyectos(Integer idTipoProyecto) throws IntranetException {
        CtTiposProyecto oldTipoProyecto = tipoProyectoRepository.findById(idTipoProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND));
        oldTipoProyecto.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        oldTipoProyecto.setFechaBaja(new Date(System.currentTimeMillis()));
        return tipoProyectoRepository.save(oldTipoProyecto);
    }

    /**
     * Método que activa una Categoría de proyecto (tipo de proyecto) que previamente se había dado de baja.
     * @param tiposProyecto Objeto categoría de proyecto (tipo de proyecto) seleccionado.
     * @return Devuelve la categoría de proyecto (tipo proyecto) con fecha de baja, usuario que hace la modificación y
     * que había dado de baja en null.
     * @throws IntranetException Llama al error en caso que no se pueda activar la categoría de proyecto (tipo proyecto).
    */
    @Override
    public CtTiposProyecto ActivarTipoProyecto(CtTiposProyecto tiposProyecto) throws IntranetException {
        CtTiposProyecto oldTiposProyecto = tipoProyectoRepository.findById(tiposProyecto.getIdTipoProyecto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PROJECT_TYPE_NOT_FOUND));

        oldTiposProyecto.setFechaBaja(null);
        oldTiposProyecto.setIdCiaUsuarioBaja(null);
        oldTiposProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());

        return tipoProyectoRepository.save(oldTiposProyecto);
    }

    /**
     * Implementación del método para obtener proyectos por fecha de alta o modificación.
     *
     * @param fecha Fecha mínima para filtrar.
     * @param page  Número de página.
     * @param size  Tamaño de la página.
     * @return Página de proyectos que cumplen con los criterios.
     */
    @Override
    public Page<CtTiposProyecto> getByFechaAltaOrFechaModi(Date fecha, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return tipoProyectoRepository.findByFechaAltaAfterOrFechaModiAfter(fecha, fecha, pageable);
    }

}
