package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.dto.EmpleadosDTO;
import es.futurespace.intranet.entity.mantenimiento.ClClientes_beca;
import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EstadosProyectoRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import es.futurespace.intranet.utils.enums.EstadosProyectoEnum;
import es.futurespace.intranet.utils.enums.RolesEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class EstadosProyectoServiceImpl implements EstadosProyectoService {
    private final AuthenticationFacade principal;
    private final EstadosProyectoRepository estadosProyectoRepository;
    private final RolesService rolesService;


    public EstadosProyectoServiceImpl(EstadosProyectoRepository estadosProyectoRepository, AuthenticationFacade principal, RolesService rolesService) {
        this.estadosProyectoRepository = estadosProyectoRepository;
        this.principal = principal;
        this.rolesService = rolesService;
    }

    /**
     * método que devuelve una lista con todos los estadosProyecto. El parametro booleano que define
     * si se devuelven todos los estadosProyecto o solo los activos
     *
     * @param filterActive parametro booleano que define si se devuelven todos los estadosProyecto o solo los activos
     * @return la lista de estadosProyecto con status 200 (OK)
     */
    @Override
    public Page<CtEstadosProyecto> getAllEstadosProyecto(Pageable pageable, boolean filterActive) throws IntranetException {
        Integer idCiaEmpleado= SecurityUtils.getCurrentUserUidCia();
        EmpleadosDTO empleado=rolesService.getEmpleadoWithRoles(idCiaEmpleado);
        Boolean isAdmin= false;
        for (Integer rol:empleado.getIdRoles()){
            if(RolesEnum.ROLE_ADMIN.getIdRol()==rol){
                isAdmin=true;
                break;
            }
        }

        Page<CtEstadosProyecto> result;
        Integer[] ids = new Integer[0];
        if(!isAdmin) {
            List<EstadosProyectoEnum> estados = new ArrayList<>(EstadosProyectoEnum.ESTADOS_ADMIN);
            ids = estados.stream()
                    .map(EstadosProyectoEnum::getIdEstadoProyecto)
                    .toArray(Integer[]::new);

            result = estadosProyectoRepository.findAllEstadosNotAdmin(pageable,ids);
        } else {
            if(filterActive) {
                result = estadosProyectoRepository.findAllEstadosProyectoActivos(pageable, ids);
            } else {
                result = estadosProyectoRepository.findAllEstadosProyecto(pageable,ids);
            }
        }

        return result;
    }

    @Override
    public List<CtEstadosProyecto> getAllEstadosProyectoList(boolean filterActive) throws IntranetException {
        Integer[] ids = new Integer[0];
        List<CtEstadosProyecto> result;
        if(filterActive) {
            result = estadosProyectoRepository.findAllEstadosProyectoActivos(ids);
        }
        else {
            result = estadosProyectoRepository.findAllEstadosProyecto(ids);
        }
        return result;
    }

    /**
     * Método que devuelve una lista con los estados de proyecto que corresponden a un proyecto activo o a cualquier
     * proyecto
     *
     * @param filterActive booleano para indicar si se quieren solo los estados para proyectos activos (true) o los
     *                     estados para todos los proyectos (false).
     * @return la lista de estadosProyecto
     */
    @Override
    public List<CtEstadosProyecto> getEstadosProyectoForActiveProjectsOrAllProjects(boolean filterActive) {
        List<EstadosProyectoEnum> estados = new ArrayList<>(EstadosProyectoEnum.ESTADOS_ACTIVOS);
        if (!filterActive) {
            estados.addAll(new ArrayList<>(EstadosProyectoEnum.ESTADOS_CERRADOS));
        }

        Integer[] ids = estados.stream()
                .map(EstadosProyectoEnum::getIdEstadoProyecto)
                .toArray(Integer[]::new);
        return estadosProyectoRepository.getEstadosProyectoById(ids);
    }


    /**
     * Metodo que crea un nuevo estadosProyecto dado de alta en la base de datos
     *
     * @return el estadosProyecto insertadi con status 200 (OK)
     * @throws IntranetException si no se puede crear el estadosProyecto (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto createEstadosProyecto(CtEstadosProyecto estadoProyecto) throws IntranetException {
        // comprobar si ya existe un estado proyecto con el nombre dado
        if (estadosProyectoRepository.existsByNombre(estadoProyecto.getNombre())) {
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
        }
        // guardamos el nuevo estado proyecto asignando como autor el usuario autenticado
        estadoProyecto.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return estadosProyectoRepository.save(estadoProyecto);
    }

    /**
     * Método para actualizar los datos de un estadosProyecto
     *
     * @param estadosProyecto estadosProyecto modificado para actualizar en Base de datos
     * @return el estadosProyecto modificado
     * @throws Exception en el caso de que no se pueda modificar (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto updateEstadosProyecto(CtEstadosProyecto estadosProyecto) throws IntranetException {
        CtEstadosProyecto oldEstadosProyecto = estadosProyectoRepository.findById(estadosProyecto.getIdEstadoProyecto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND));

        /********************************************************************************************************************
         * Modificacion: se ha modificado lo mismo que en el caso de los estados de las ofertas (también en Mantenimiento), *
         * cada vez que se introduzca el mismo nombre que ya estaba, no se mostrará ningun mensaje de error, dicho          *
         * mensaje solo se mostrará cuando se introduzca un nombre ya existente en BBDD y que no sea el mismo que estaba.   *
         ********************************************************************************************************************/

        List<CtEstadosProyecto> listaEstadosProyecto = estadosProyectoRepository.findAll();

        if(oldEstadosProyecto.getNombre().equalsIgnoreCase(estadosProyecto.getNombre())) //Mismo nombre.
        {
            oldEstadosProyecto.setNombre(estadosProyecto.getNombre());
            oldEstadosProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        }
        else //Dos casos a considerar.
        {
            for(int i=0; i < listaEstadosProyecto.size(); i++)
            {
                //Si el nombre introducido ya existe, se mostrará el mensaje de error...
                if(listaEstadosProyecto.get(i).getNombre().equalsIgnoreCase(estadosProyecto.getNombre()))
                {
                    throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
                }
                /*else //...si no existe, entonces se guardará.
                {
                    oldEstadosProyecto.setNombre(estadosProyecto.getNombre());
                    oldEstadosProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());
                }*/
            }
        }
        //Se actualiza el objeto en BBDD.
        oldEstadosProyecto.setNombre(estadosProyecto.getNombre());
        oldEstadosProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        return estadosProyectoRepository.save(oldEstadosProyecto);



        // comprobar que el nuevo nombre no existiese anteriormente
        /*if (estadosProyectoRepository.existsByNombre(estadosProyecto.getNombre())) {
            throw new IntranetException(ErroresEnum.ESTADOS_PROYECTO_ALREADY_EXISTS);
        }
        oldEstadosProyecto.setNombre(estadosProyecto.getNombre());
        // insertamos el usuario que le está realizando la modificación
        oldEstadosProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return estadosProyectoRepository.save(oldEstadosProyecto);*/
    }

    /**
     * Método para activar los datos de un estadosProyecto
     *
     * @param estadoProyecto estadosProyecto modificado para activar en Base de datos
     * @return el estadosProyecto activado
     * @throws Exception en el caso de que no se pueda activar (nombre nulo o ya existe)
     */
    @Override
    public CtEstadosProyecto activarEstadosProyecto(CtEstadosProyecto estadoProyecto) throws IntranetException {
        CtEstadosProyecto oldEstadosProyecto = estadosProyectoRepository.findById(estadoProyecto.getIdEstadoProyecto())
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND));
        // aseguramos que se elimina la fecha de baja y el usuario que lo dio de baja
        oldEstadosProyecto.setFechaBaja(null);
        oldEstadosProyecto.setIdCiaUsuarioBaja(null);
        // insertamos el usuario que la está realizando la modificación
        oldEstadosProyecto.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        // actualizamos el objeto en base de datos
        return estadosProyectoRepository.save(oldEstadosProyecto);
    }

    // Estados de proyecto registrados a partir de una fecha de alta o de modificación
    @Override
    public Page<CtEstadosProyecto> findByFechaAltaDesdeOrFechaModiDesde(LocalDateTime fecha, Pageable pageable) {
        return estadosProyectoRepository.findByFechaAltaGreaterThanEqualOrFechaModiGreaterThanEqual(fecha, fecha, pageable);
    }


    /**
     * Método para dar de baja un estadosProyecto sin borrarlo de la base de datos
     *
     * @param idEstadoProyecto id del estadosProyecto al que se quiere dar de baja
     * @return el estadosProyecto dado de baja
     * @throws Exception en el caso de que no se pueda dar de baja un estadosProyecto porque no exista
     */
    @Override
    public CtEstadosProyecto bajaEstadosProyecto(Integer idEstadoProyecto) throws IntranetException {
        CtEstadosProyecto estadoProyecto = estadosProyectoRepository.findById(idEstadoProyecto)
                .orElseThrow(() -> new IntranetException(ErroresEnum.ESTADOS_PROYECTO_NOT_FOUND));
        // actualizamos el usuario que lo ha dado de baja
        estadoProyecto.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        estadoProyecto.setFechaBaja(new Date(System.currentTimeMillis()));
        // actualizamos el objeto en base de datos
        return estadosProyectoRepository.save(estadoProyecto);
    }

}
