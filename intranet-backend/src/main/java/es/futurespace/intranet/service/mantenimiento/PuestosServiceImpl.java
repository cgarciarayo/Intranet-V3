package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.DateUtil;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Clase que implementa interfaz PuestosService para la gestión de operaciones relativas a Puestos
 */
@Service
@Log4j2
public class PuestosServiceImpl implements PuestosService {
    // encapsulado de las propiedades del usuario autenticado en la aplicación
    private final AuthenticationFacade principal;
    private final PuestosRepository puestosRepository;

    private final EmpleadosService empleadosService;

    public PuestosServiceImpl(PuestosRepository puestosRepository, EmpleadosService empleadosService,
                              AuthenticationFacade principal) {
        this.puestosRepository = puestosRepository;
        this.empleadosService = empleadosService;
        this.principal = principal;
    }

    /**
     * Método que obtiene una lista con todos los puestos de la Base de Datos
     *
     * @return la lista de CtPuestos
     */
    @Override
    public List<CtPuestos> getAllPuestos() {
        return puestosRepository.findAllPuestos();
    }

    /**
     * Método para recuperar todos los puestos activos
     *
     * @return listado de objetos Ctpuestos con los puestos activos
     */
    @Override
    public List<CtPuestos> getAllPuestosActivos() {
        return puestosRepository.findAllActive();
    }

    /**
     * Servicio para devolver el coste/hora de un puesto
     * @param idPuesto
     * @param proyectoFechaInicio
     * @return
     */
    public double obtenerCosteHora(Integer idPuesto, Date proyectoFechaInicio) {
        Integer periodo = DateUtil.getYear(proyectoFechaInicio);
        Pageable primerElemento = PageRequest.of(0,1);
        List <Double> costesHora = puestosRepository.findHistoricalPuestoByDate(idPuesto, periodo, primerElemento);
        Double costeHora = (!costesHora.isEmpty()) ? costesHora.get(0) : null;

        if(costeHora == null) {
            Optional<CtPuestos> puesto = puestosRepository.findById(idPuesto);

            if(puesto.isPresent()) {
                costeHora = puesto.get().getCosteHora();
            }
        }

        return costeHora;
    }

    /**
     * Método para dar de alta un nuevo puesto
     *
     * @param puesto Puesto que se va a insertar en Base de Datos
     * @return el puesto que se da de alta
     * @throws IntranetException en el caso de que no se pueda dar de alta (nombre o costeHora nulos, o ya
     *                           exista el puesto)
     */
    @Override
    public CtPuestos createPuesto(CtPuestos puesto) throws IntranetException {
        // comprobar si ya existe el puesto
        if (puestosRepository.existsByNombreAndFechaBajaNull(puesto.getNombre())) {
            throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
        }
        if (puestosRepository.existsByNombreAndFechaBajaNotNull(puesto.getNombre())) {
            CtPuestos puestoExistente = puestosRepository.findByNombre(puesto.getNombre());
            puestoExistente.setFechaBaja(null);
            puestoExistente.setIdCiaUsuarioBaja(null);
            puestoExistente.setPeriodo(puesto.getPeriodo());
            if(puesto.getCosteHora() !=null){
                puestoExistente.setCosteHora(puesto.getCosteHora());
            }
            puesto = puestosRepository.save(puestoExistente);
        }
        else {
            // guardamos el nuevo puesto asignando como autor el usuario autenticado
            puesto.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
            puesto = puestosRepository.save(puesto);
        }
        return puesto;
    }

    /**
     * Método para actualizar un Puesto
     *
     * @param puesto Puesto modificado para actualizar en Base de datos
     * @return el puesto modificado
     * @throws IntranetException en el caso de que no se pueda modificar (nombre o costeHora nulos, o ya
     *                           exista la nombre)
     */
    @Override
    public CtPuestos updatePuestos(CtPuestos puesto) throws IntranetException {
        CtPuestos oldPuesto = puestosRepository.findById(puesto.getIdPuesto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND));

        // comprobar que el nuevo nombre no existiese anteriormente
        if (!puesto.getNombre().equals(oldPuesto.getNombre()) && puestosRepository.existsByNombre(puesto.getNombre())) {
            throw new IntranetException(ErroresEnum.PUESTO_ALREADY_EXISTS);
        }
        // insertamos el usuario que está realizando la modificación
        puesto.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return puestosRepository.save(puesto);
    }

    /**
     * Da de alta un estado de oferta utilizando el usuario autenticado como autor.
     *
     * @return CtPuestos Puesto habilitado de nuevo
     * @throws IntranetException ESTADO_OFERTA_NOT_FOUND
     */
    public CtPuestos activarPuestos(CtPuestos puesto) throws IntranetException {
        CtPuestos oldPuesto = puestosRepository.findById(puesto.getIdPuesto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND));
        // aseguramos que se elimina la fecha de baja y el usuario que lo dio de baja
        oldPuesto.setFechaBaja(null);
        oldPuesto.setIdCiaUsuarioBaja(null);
        // insertamos el usuario que la está realizando la modificación
        oldPuesto.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return puestosRepository.save(oldPuesto);
    }

    /**
     * Método para dar de baja de manera logica un Puesto
     *
     * @param idPuesto id del puesto al que se quiere dar de baja
     * @return el puesto dado de baja
     * @throws IntranetException en el caso de que no se pueda dar de baja un puesto porque no exista
     */
    @Override
    public CtPuestos bajaPuestos(Integer idPuesto) throws IntranetException {
        CtPuestos puesto = puestosRepository.findById(idPuesto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.PUESTOS_NOT_FOUND));

        // comprobar si el puesto está en uso por algún empleado activo
        if (!empleadosService.findEmpleadoByIdPuesto(idPuesto).isEmpty()) {
            throw new IntranetException(ErroresEnum.POSITION_ID_FOUND);
        }

        // actualizamos el usuario que lo ha dado de baja
        puesto.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        puesto.setFechaBaja(new Date(System.currentTimeMillis()));
        puesto.setConRentabilidad(false);
        // actualizamos el objeto en base de datos
        return puestosRepository.save(puesto);
    }
}
