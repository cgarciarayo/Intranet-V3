package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposActividad;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.TiposActividadRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

/**
 * Servicio de la Interfaz TiposActividadService
 */
@Service
public class TiposActividadServiceImpl implements TiposActividadService {

    private final AuthenticationFacade principal;
    private final TiposActividadRepository tiposActividadRepository;

    public TiposActividadServiceImpl(TiposActividadRepository tiposActividadRepository, AuthenticationFacade principal) {
        this.tiposActividadRepository = tiposActividadRepository;
        this.principal = principal;
    }

    /**
     * Método para dar de alta un nuevo ctTiposActividad.
     *
     * @param ctTiposActividad ctTiposActividad que se va a insertar en la base de datos.
     * @return el ctTiposActividad que se da de alta.
     * @throws IntranetException en caso de violación de integridad de la base de datos (por ejemplo, si el nombre ya existe).
     */
    @Override
    public CtTiposActividad createTipoActividad(CtTiposActividad ctTiposActividad) throws IntranetException {
        try {
            // Guardamos el nuevo tipo de actividad asignando como autor al usuario autenticado
            ctTiposActividad.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
            return tiposActividadRepository.save(ctTiposActividad);
        } catch (DataIntegrityViolationException e) {
            // Si la base de datos lanza una violación de integridad (nombre duplicado)
            throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_ALREADY_EXISTS);
        }
    }

    /**
     * Método para actualizar un ctTiposActividad
     *
     * @param ctTiposActividad ctTiposActividad modificado para actualizar en Base de datos
     * @return el ctTiposActividad modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o repetido)
     */
    @Override
    public CtTiposActividad updateTipoActividad(CtTiposActividad ctTiposActividad) throws IntranetException {
        try {
            // Obtener el tipo de actividad existente
            CtTiposActividad oldTipoActividad = tiposActividadRepository.findById(ctTiposActividad.getIdTipoActividad())
                    .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND));

            // Copiamos las propiedades modificadas
            PropertyUtils.copyNonNullProperties(ctTiposActividad, oldTipoActividad);

            // Insertamos el usuario que ha realizado la modificación
            oldTipoActividad.setIdCiaUsuarioModi(principal.getLoggedIdCia());

            // Guardamos el objeto en base de datos
            return tiposActividadRepository.save(oldTipoActividad);
        } catch (DataIntegrityViolationException e) {
            // Si la base de datos lanza una violación de integridad (nombre duplicado)
            throw new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_ALREADY_EXISTS);
        }
    }

    /**
     * Método para dar de baja un tipoActividad
     *
     * @param idTipoActividad id del tipoActividad al que se quiere dar de baja
     * @return el tipoActividad dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un tipoActividad porque no exista
     */
    @Override
    public CtTiposActividad bajaTipoActividad(Integer idTipoActividad) throws IntranetException {
        CtTiposActividad tipoActividad = tiposActividadRepository.findById(idTipoActividad)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND));
        tipoActividad.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        tipoActividad.setFechaBaja(new Date(System.currentTimeMillis()));
        return tiposActividadRepository.save(tipoActividad);
    }

    /**
     * Método que obtiene una lista con todos los tipoActividad de la Base de Datos
     *
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    @Override
    public List<CtTiposActividad> getAllTipoActividad(boolean filterActive) {
        return filterActive ? tiposActividadRepository.findTiposActividadActivos() : tiposActividadRepository.findAll();
    }

    @Override
    public List<CtTiposActividad> getTipoActividadProyecto0(boolean filterActive){
        return filterActive ? tiposActividadRepository.findTiposActividadActivosSinDesarrollo() : tiposActividadRepository.findAll();
    }
    /**
     * Método que obtiene una lista con un tipoActividad de la Base de Datos
     *
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    @Override
    public List<CtTiposActividad> getActividad(boolean filterActive) {
        return filterActive ? tiposActividadRepository.findTiposActividadActivosOtrosProyectos() : tiposActividadRepository.findAll();
    }
    /**
     * Método que obtiene una lista con dos tipoActividad de la Base de Datos
     *
     * @param filterActive booleano que indica si tiene que filtrar por activos
     * @return la lista de tipoActividad
     */
    @Override
    public List<CtTiposActividad> getActividadOtrosEstados(boolean filterActive) {
        return filterActive ? tiposActividadRepository.findTiposActividadActivosOtrosProyectosEstadoPropuesta() : tiposActividadRepository.findAll();
    }

    /**
     * Método que obtiene un tipoActividad en función del idTipoActividad pasado por parámetro
     *
     * @param idTipoActividad id del tipoActividad que se quiere obtener
     * @return el tipoActividad que coincide con el idTipoActividad pasado por parámetro
     * @throws IntranetException si no encuentra el tipoActividad
     */
    @Override
    public CtTiposActividad getTipoActividad(Integer idTipoActividad) throws IntranetException {
        return tiposActividadRepository.findById(idTipoActividad)
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND));
    }

    @Override
    public CtTiposActividad activarTipoActividad(CtTiposActividad tipoActividad) throws IntranetException {
        CtTiposActividad oldTiposActividad = tiposActividadRepository.findById(tipoActividad.getIdTipoActividad())
                .orElseThrow(() -> new IntranetException(ErroresEnum.TIPO_ACTIVIDAD_NOT_FOUND));
        oldTiposActividad.setIdCiaUsuarioBaja(null);
        oldTiposActividad.setFechaBaja(null);
        oldTiposActividad.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return tiposActividadRepository.save(oldTiposActividad);
    }


    /**
     * Método que obtiene la lista de actividades activas en un rango de fechas
     *
     * @param fechaInicio  Date fecha de incio  que selecciona el usuario
     * @param fechaFin     Date fecha de fin que selecciona el usuario
     * @return listado de objetos CtTiposActividad con las actividades activas en un rango de fechas
     */
    public List<CtTiposActividad> getAllActiveActivityTypesOnDateRange(Date fechaInicio, Date fechaFin) {
        return tiposActividadRepository.getAllActiveActivityTypesOnDateRange(fechaInicio, fechaFin);
    }

    public List<CtTiposActividad> getAllTipoPermisoActivity() throws IntranetException{
        try {
           return tiposActividadRepository.getAllTipoPermisoActivity();
        }catch (Exception e){
            throw new IntranetException(CtTiposActividad.class, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
