package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import lombok.extern.log4j.Log4j2;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Clase que implementa interfaz UnidadesEjecucionService para la gestion de operaciones relativas a Unidades de Ejecucion
 */
@Service
@Log4j2
public class UnidadesEjecucionServiceImpl implements UnidadesEjecucionService {
    private final AuthenticationFacade principal;
    private final UnidadEjecucionRepository unidadEjecucionRepository;
    private final EmpleadosRepository empleadosRepository;

    UnidadesEjecucionServiceImpl(UnidadEjecucionRepository unidadEjecucionRepository, EmpleadosRepository empleadosRepository, AuthenticationFacade principal) {
        this.unidadEjecucionRepository = unidadEjecucionRepository;
        this.empleadosRepository = empleadosRepository;
        this.principal = principal;
    }

    /**
     * Crea una nueva unidad de ejecución.
     *
     * @param unidadEjecucion Objeto con los datos de la nueva unidad de ejecución.
     * @return La unidad de ejecución creada.
     * @throws IntranetException Si ya existe una unidad con el mismo nombre o si ocurre algún error en la operación.
     */
    @Override
    public CtUnidadesEjecucion createUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) throws IntranetException {
        try {
            unidadEjecucion.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
            return unidadEjecucionRepository.save(unidadEjecucion);
        } catch (DataIntegrityViolationException e) {
            throw new IntranetException(ErroresEnum.EU_ALREADY_EXISTS);
        }
    }

    /**
     * Actualiza los datos de una unidad de ejecución existente.
     *
     * @param unidadEjecucion CtUnidadesEjecucion para actualizar en Base de datos.
     * @return La unidad de ejecución actualizada.
     * @throws IntranetException Si ocurre un error o si ya existe una unidad con el mismo nombre.
     */
    @Override
    public CtUnidadesEjecucion updateUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) throws IntranetException {
        try {
            CtUnidadesEjecucion existingUnidadEjecucion = unidadEjecucionRepository.findById(unidadEjecucion.getIdUnidadEjecucion())
                    .orElseThrow(() -> new IntranetException(ErroresEnum.EU_NOT_FOUND));

            existingUnidadEjecucion.setNombre(unidadEjecucion.getNombre());
            existingUnidadEjecucion.setIdCiaDirector(unidadEjecucion.getIdCiaDirector());
            existingUnidadEjecucion.setIdCiaPM(unidadEjecucion.getIdCiaPM());
            existingUnidadEjecucion.setIdCiaUsuarioModi(principal.getLoggedIdCia());
            existingUnidadEjecucion.setFechaModi(new Date());
            return unidadEjecucionRepository.save(existingUnidadEjecucion);
        } catch (DataIntegrityViolationException e) {
            throw new IntranetException(ErroresEnum.EU_ALREADY_EXISTS);
        }
    }

    @Override
    public List<CtUnidadesEjecucion> getAllUnits() {
        return unidadEjecucionRepository.findAll();
    }

    public List<CtUnidadesEjecucion> getAllUnidadesEjecucion(String vistaOrigen) {
        List<CtUnidadesEjecucion> listUnidadesEjecucion = new ArrayList<>();
        try {
            if (vistaOrigen.equals(Constants.EMPLEADOS)) {
                listUnidadesEjecucion = unidadEjecucionRepository.findAll();
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_GET_UNIDADEJECUCION, e.getMessage(), vistaOrigen);
            throw e;
        }
        return listUnidadesEjecucion;
    }

    @Override
    public Page<UnidadesEjecucionDTO> getUnidadesEjecicion(Boolean activos, Pageable pageable, String userTextFilter) {
        Page<UnidadesEjecucionDTO> unidadesEjecucionDTOPage;
        Page<CtUnidadesEjecucion> unidadesEjecucions;
        if (Boolean.TRUE.equals(activos)) {
            unidadesEjecucions = unidadEjecucionRepository.getUnidadesEjecucionActivas(pageable, userTextFilter);
        } else {
            unidadesEjecucions = unidadEjecucionRepository.getTodasLasUnidadesEjecucion(pageable, userTextFilter);
        }
        unidadesEjecucionDTOPage = this.setEmpleadosPaginados(unidadesEjecucions);
        return unidadesEjecucionDTOPage;
    }

    /**
     * Metodo que obtiene todas las unidades de ejecucion activas
     *
     * @return listado de objetos CtUnidadesEjecucion con las unidades de ejecucion activas
     */
    @Override
    public List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList() {
        return unidadEjecucionRepository.searchActives();
    }

    /**
     * Metodo que obtiene una lista con todos las unidades de ejecucion en formato no pageable
     *
     * @return la lista de CtUnidadesEjecucion
     */
    @Override
    public List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage() {
        return unidadEjecucionRepository.findAll();
    }

    /**
     * Metodo para dar de baja de manera logica una Unidad de Ejecucion
     *
     * @param idUnidadEjecucion id de la unidad de ejeecucion a dar de baja
     * @return la unidad de ejecucion dada de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja la unidad de ejecucion
     */
    @Override
    public CtUnidadesEjecucion deleteUnidadEjecucion(Integer idUnidadEjecucion) throws IntranetException {
        CtUnidadesEjecucion unidadEjecucion = unidadEjecucionRepository.findById(idUnidadEjecucion)
                .orElseThrow(() -> new IntranetException(ErroresEnum.EU_NOT_FOUND));
        // actualizamos el usuario que lo ha dado de baja y la fecha
        unidadEjecucion.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        unidadEjecucion.setFechaBaja(new Date(System.currentTimeMillis()));
        // actualizamos el objeto en base de datos
        return unidadEjecucionRepository.save(unidadEjecucion);
    }

    @Override
    public CtUnidadesEjecucion activarUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion) throws IntranetException {
        CtUnidadesEjecucion oldUnidadEjecucion = unidadEjecucionRepository.findById(unidadEjecucion.getIdUnidadEjecucion())
                .orElseThrow(() -> new IntranetException(ErroresEnum.EU_NOT_FOUND));
        oldUnidadEjecucion.setFechaBaja(null);
        oldUnidadEjecucion.setIdCiaUsuarioBaja(null);
        oldUnidadEjecucion.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return unidadEjecucionRepository.save(oldUnidadEjecucion);
    }

    /**
     * Metodo que encuentra el empleado PM de una unidad de ejecucion
     *
     * @return listado de objetos EmEmpleado de la consulta
     */
    @Override
    public EmEmpleados findEmpleadoPM(UnidadesEjecucionDTO u) {
        Integer idCiaPM = u.getIdCiaPM();
        return empleadosRepository.findByIdCiaEmpleadoLimited(idCiaPM);
    }

    /**
     * Metodo que obtiene el empleado ddirector de una unidad de ejecucion
     *
     * @param u objeto UnidadesEjecucionDTO con la informacion de la unidad de ejecucion
     * @return objeto EmEmpleado con la informacion del empleado director
     */
    @Override
    public EmEmpleados findEmpleadoDirector(UnidadesEjecucionDTO u) {
        Integer idCiaDirector = u.getIdCiaDirector();
        return empleadosRepository.findByIdCiaEmpleadoLimited(idCiaDirector);
    }

    /**
     * Metodo que setea la informacion completa del empleado director y PM (si existe) en la unidad de ejecucion
     * a partir de los campos idEmpleado
     *
     * @param unidadesEjecucion listado de CtUnidadesEjecucion con los campos de director y PM a incluir
     * @return listado de objetos UnidadesEjecucionDTO con los empleados añadidos
     */
    @Override
    public List<UnidadesEjecucionDTO> setEmpleados(List<CtUnidadesEjecucion> unidadesEjecucion) {
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList = new ArrayList<>();

        for (CtUnidadesEjecucion uE : unidadesEjecucion) {
            unidadesEjecucionDTOList.add(new UnidadesEjecucionDTO(uE));
        }

        for (UnidadesEjecucionDTO u : unidadesEjecucionDTOList) {
            u.setEmpleadoDirector(findEmpleadoDirector(u));
            if (u.getIdCiaPM() != null) {
                u.setEmpleadoPM(this.findEmpleadoPM(u));
            }
        }

        return unidadesEjecucionDTOList;
    }

    /**
     * Metodo que setea la informacion completa del empleado director y PM (si existe) en la unidad de ejecucion
     * a partir de los campos idEmpleado
     *
     * @param unidadesEjecucion listado de CtUnidadesEjecucion con los campos de director y PM a incluir
     * @return listado de objetos UnidadesEjecucionDTO con los empleados añadidos
     */
    @Override
    public Page<UnidadesEjecucionDTO> setEmpleadosPaginados(Page<CtUnidadesEjecucion> unidadesEjecucion) {
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList = new ArrayList<>();

        for (CtUnidadesEjecucion uE : unidadesEjecucion.getContent()) {
            unidadesEjecucionDTOList.add(new UnidadesEjecucionDTO(uE));
        }

        for (UnidadesEjecucionDTO u : unidadesEjecucionDTOList) {
            u.setEmpleadoDirector(findEmpleadoDirector(u));
            if (u.getIdCiaPM() != null) {
                u.setEmpleadoPM(this.findEmpleadoPM(u));
            }
        }
        return new PageImpl<>(unidadesEjecucionDTOList, unidadesEjecucion.getPageable(), unidadesEjecucion.getTotalElements());
    }

    //
    public Page<UnidadesEjecucionDTO> getAll_UnidadesEjecucion(Pageable pageable) {
        return unidadEjecucionRepository.findAll_UnidadesEjecucion(pageable);

    }

    @Override
    public CtUnidadesEjecucion getByIdUnidadEjecucion(Integer id) {
        Optional<CtUnidadesEjecucion> existingUnidadEjecucion = unidadEjecucionRepository.findById(id); // Busca la unidad de ejecucion  por su id
        if (existingUnidadEjecucion.isPresent()) {
            return existingUnidadEjecucion.orElse(null);
        }
        return null;// Devuelve la unidad de Ejecucion , o null si no se encuentra

    }

    @Override
    public List<UnidadesEjecucionDTO> findFechaModi(LocalDate fModi) {
        return unidadEjecucionRepository.findFechaModi(fModi);
    }

    @Override
    public List<UnidadesEjecucionDTO> findByIdCiaDirector(Integer id) {
        return unidadEjecucionRepository.findByIdCiaDirector(id);
    }

    @Override
    public List<UnidadesEjecucionDTO> idCiaUsuarioModi(Integer idCiaUsuarioModi) {
        return unidadEjecucionRepository.findByidCiaUsuarioModi(idCiaUsuarioModi);
    }

    @Override
    public List<UnidadesEjecucionDTO> idCiaUsuarioAlta(Integer idCiaUsuarioAlta) {
        return unidadEjecucionRepository.findByidCiaUsuarioAlta(idCiaUsuarioAlta);
    }

    @Override
    public CtUnidadesEjecucion addUnidadEjecucion(CtUnidadesEjecucion uniE) {
        log.info("Adding svp to Database ....  ");

        if (uniE.getIdUnidadEjecucion() != null && unidadEjecucionRepository.existsById(uniE.getIdUnidadEjecucion())) {
            log.info("Error: SolicitudVacacionesProyecto with ID {} already exists", uniE.getIdUnidadEjecucion());
            return null;
        }

        CtUnidadesEjecucion saved_uniE = unidadEjecucionRepository.save(uniE);
        log.info("Added svp to Database with ID {}", saved_uniE.getIdUnidadEjecucion());
        return saved_uniE;

    }

    @Override
    public CtUnidadesEjecucion save(CtUnidadesEjecucion uniE) {
        return unidadEjecucionRepository.save(uniE);
    }
}