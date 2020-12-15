package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.Proyecto;
import es.futurespace.intranet.entity.proyectos.ProyectosEmpleados;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ProyectosEmpleadosRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleado.EmpleadoServiceNOVALE;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.Mail;
import es.futurespace.intranet.utils.definitions.MailConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Service;

import javax.inject.Inject;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/** Clase que implementa los metodos de la interfaz ProyectosEmpleadosService (metodos relacionados con los equipos de trabajo de un proyecto) */
@Service
public class ProyectosEmpleadosServiceImpl implements ProyectosEmpleadosService {

    private final Logger log = FsLogManager.getLogger(ProyectosEmpleadosServiceImpl.class);

    @Inject
    private ProyectosEmpleadosRepository proyectosEmpleadosRepository;

    @Inject
    private ProyectoRepository proyectoRepo;

    @Inject
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private EmpleadoServiceNOVALE empleadoServiceNOVALE;


    /**
     * Obtener una lista de ProyectosEmpleados asignados al proyecto introducido por parametros
     * @param id - id del proyecto
     * @return*/
    public Optional<ProyectosEmpleados> findById(Long id) {
        return proyectosEmpleadosRepository.findById(id);
    }

    /**
     * Obtener una lista de Empleado asignados al proyecto introducido por parametros
     * @param id - id del proyecto
     * */
    public List<EmEmpleados> getEmpleadoPorProyecto(Integer id) {
        List<EmEmpleados> empleados = proyectosEmpleadosRepository.findByIdEmpleadosDelProyecto(id);
        return empleados;
    }

    /**
     * Obtener una lista de ids de proyecto de proyectos con empleado asignado
     * */
    public List<Long> empleadosProyectoIdOnly(){
        log.debug("REST request to get all Proyectos with Empleados");
        List<Long> proyectos = null;
        try {
            proyectos = proyectosEmpleadosRepository.getCountEmpleadosProyecto();
            log.debug("Número de proyectos con empleados: {}", proyectos.size());
        } catch (Exception e) {
            log.error("ha surgido un error al tratar de obtener los proyectos con empleados");
        }
        return proyectos;
    }

    /**
     * Obtener una lista de ids de empleados asignados al proyecto pasado por parametro
     * */
    public List<Long> getIdByIdEmpleadosDelProyecto(Long id){
        return proyectosEmpleadosRepository.getIdByIdEmpleadosDelProyecto(id);
    }

    @Override
    public List<EmEmpleados> findByIdProyectoAndfInicioAndfFin(Long idProyecto, Date fInicio, Date fFin) {
        return null;
    }

    /**
     *
     * Obtener una lista de ProyectosEmpleados asignados al proyecto por id de proyecto fecha de inicio y fin
     * */
   public  List<ProyectosEmpleados> findByIdProyecto(Integer id){
        return proyectosEmpleadosRepository.findByIdProyecto(id);
   }

    /**
     * Obtiene un objeto ProyectosEmpleados por id de empleado y proyecto
     * @param idE - id empleado
     * @param idP - id proyecto
     * @return - Objeto ProyectosEmpleados
     */
    public ProyectosEmpleados findByIdEmpleadoAndIdProyecto(Integer idE, Integer idP){
        return proyectosEmpleadosRepository.findByIdEmpleadoAndIdProyecto(idE, idP);
    }

    /**
     * Metodo para asignar el equipo de trabajo a un proyecto
     * @param equipoTrabajo - equipo de trabajo
     * @param idProyecto - id de proyecto
     * @return correo a enviar
     * @throws IntranetException
     */
    public List<Mail> asignarEquipoTrabajo(List<String> equipoTrabajo, Integer idProyecto) throws IntranetException {
        log.info("Lista de empleados del proyecto {} - {}", idProyecto, equipoTrabajo);

        EmEmpleados empleado = SecurityUtils.getCurrentUser();
        if (empleado == null) {
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        List<Mail> correos = new ArrayList<>();

        /*Siempre vamos a recibir al menos un id en equipo de trabajo, porque no se puede guardar un proyecto sin
         * incorporar al equipo al PL.
         * Desde el front, siempre vamos a recibir los empleados que queremos que estén el proyecto, por lo que, lo
         * que hubiese antes nos va a dar igual. Siempre vamos a gaurdar el conjunto de empleados que se reciban.*/

        List<Long> listAuxLong = new ArrayList<>();


        for (int i = 0; i < equipoTrabajo.size(); i++){
            listAuxLong.add(Long.parseLong(equipoTrabajo.get(i)));
        }

        List<EmEmpleados> empleadosNuevos = empleadoRepository.empleadosPorIds(listAuxLong);
        List<ProyectosEmpleados> empleadosProyecto = proyectosEmpleadosRepository.findByIdProyecto(idProyecto);
        List<EmEmpleados> empleadosAnteriores = proyectosEmpleadosRepository.findByIdEmpleadosDelProyecto(idProyecto);
        Proyecto proyecto = proyectoRepo.findProyectoById(idProyecto);

        //Si alguno de los que ya estaban asignados al proyecto, no está en la lista nueva
        //lo eliminamos
        for (ProyectosEmpleados ep: empleadosProyecto) {
            try{
                //Si hay más de una asignación de un idEmp para ese idPro, saltará la excepción.
                proyectosEmpleadosRepository.findByIdEmpleadoAndIdProyecto(ep.getEmpleado().getIdEmpleado(), ep.getProyecto().getId());
                if(!empleadosNuevos.contains(ep.getEmpleado())){
                    log.info("Desasignamos al empleado {} del proyecto {}", ep.getEmpleado().getIdCiaEmpleado(), ep.getProyecto().getId());
                    proyectosEmpleadosRepository.delete(ep);
                }
            } catch (IncorrectResultSizeDataAccessException nure){
                //Si un empleado se ha guardado varias veces, lo eliminamos
                log.warn("Se ha encontrado el empleado {} asignado varias veces al proyecto {}", ep.getEmpleado().getIdEmpleado(), ep.getProyecto().getId());
                proyectosEmpleadosRepository.delete(ep);
                throw nure;
            }
        }

        //Si en la lista recibida, hay empleados que no estaban antes, los agregamos
        for (EmEmpleados nuevo : empleadosNuevos) {
            if (!empleadosAnteriores.contains(nuevo)) {
                // dar de alta
                ProyectosEmpleados proyectoEmpleado = new ProyectosEmpleados();
                proyectoEmpleado.setEmpleado(nuevo);
                proyectoEmpleado.setProyecto(proyecto);
                proyectoEmpleado.setFechaInicio(proyecto.getFinicio());
                proyectoEmpleado.setFechaFin(proyecto.getFfin());
                proyectoEmpleado.setFechaAlta(new Date(System.currentTimeMillis()));
                proyectoEmpleado.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());

                log.info("sending message to Empleado " + nuevo.getNombre() + " with email: " + nuevo.getEmail());
                String texto_subject = String.format(MailConstants.PROYECTO_IMPUTADO_SUBJECT,proyecto.getId(),proyecto.getDescripcion());
                String texto_body = String.format(MailConstants.PROYECTO_IMPUTADO_BODY,proyecto.getDescripcion(),proyecto.getId());

                correos.add(new Mail(nuevo.getEmail(), "", texto_subject, texto_body));
                proyectosEmpleadosRepository.saveAndFlush(proyectoEmpleado);
            }
        }
        return correos;
    }

    /** Obtiene una lista de los empleados que no han imputado al proyecto
     * @param idProyecto  - ide de proyecto
     * @param  periodo - perido de imputacion
     * @return - Lista de empleados*/
    public List<EmEmpleados> getEmpleadosNoHanImputadoAlProyecto (Long idProyecto ,  String periodo) throws IntranetException {

        EmEmpleados empleado =SecurityUtils.getCurrentUser();

        //Comprobacion usuario logueado si tiene permisos para realizar la consulta
        if (null == empleado || (!empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.ADMIN)) && !empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.MANAGER)) && !empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.JEFE_PROYECTO)) &&
                !empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.COMERCIAL)) && !empleado.getAuthorities().contains(new Authority(AuthoritiesConstants.VALIDADOR)))) {
            log.info("El usuario logueado no tiene el rol requerido para realizar la consulta : getEmpleadosNoHanImputadoAlProyecto : 89");
            throw new IntranetException(ErroresEnum.FORBIDDEN);
        }

        //Lista de empleados que están vinculados al proyecto
        List<Long> empleadosEnProyecto = getIdByIdEmpleadosDelProyecto(idProyecto);

        //Split para sacar los periodos inicio y fin
        String[] fechas = periodo.split(" ");

        //Carga de empleados que han imputado al proyecto en los periodos que pasamos como parametro
        List<EmEmpleados> empNoHanImputadoprImputado = findByIdProyectoAndfInicioAndfFin(idProyecto, Date.valueOf(fechas[0]), Date.valueOf(fechas[1]));
        List<EmEmpleados> empDeProyectoSinImputar = new ArrayList<>();

        //Carga en la lista los empleados que no han imputado al proyecto
        for (Long idemp : empleadosEnProyecto) {
            //Si la lista de empleados que no han imputado al proyecto no contiene a los empleados que pertenecen al proyecto, se agregan a la lista de pendientes.
            if (!empNoHanImputadoprImputado.contains(empleadoServiceNOVALE.findEmpleadoById(idemp))) {
                empDeProyectoSinImputar.add(empleadoServiceNOVALE.findEmpleadoById(idemp));
            }
        }

        return empDeProyectoSinImputar;

    }
}
