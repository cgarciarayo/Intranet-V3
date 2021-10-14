package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.List;

import static es.futurespace.intranet.exception.ErroresEnum.*;

@Service
public class ValidadoresServiceImpl implements ValidadoresService{

	// Constantes de clase
	private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
	private static final Logger errorLog = FsLogManager.getErrorLog();
	private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
	private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

	private final ValidadoresRepository validadoresRepository;

	private final ProyectoRepository proyectoRepository;

	private final EmpleadosRepository empleadosRepository;

	@Autowired
	public ValidadoresServiceImpl(ValidadoresRepository validadoresRepository, ProyectoRepository proyectoRepository,
								  EmpleadosRepository empleadosRepository) {
		this.validadoresRepository = validadoresRepository;
		this.proyectoRepository = proyectoRepository;
		this.empleadosRepository = empleadosRepository;
	}


	/**
	 * Método para obtener una lista de validadores a partir del id del proyecto
	 * @param idProyecto id del proyecto del que se quieren obtener los validadores
	 * @param userLogged usuario que está realizando la operación
	 * @return una lista con los validadores, si no los hay devolverá una lista vacia
	 * @throws IntranetException cuando el proyecto no existe en la tabla PR_PROYECTOS
	 */
	public List<PrValidadores> getValidadoresByIdProyecto (@NotNull Integer idProyecto, String userLogged) throws IntranetException{
		if (proyectoRepository.getProyectoById(idProyecto)==null){
			log.info("[{}] - Project with code {} does not exist. Can not get its validators.", userLogged,
					idProyecto);
			throw new IntranetException(PROJECT_NOT_EXIST_WHEN_SEARCH_FOR_VALIDATORS);
		}
		log.info("[{}] - Getting validators for project {}",userLogged,idProyecto);
		List<PrValidadores> validadoresList;
		try {
			validadoresList = validadoresRepository.findByIdProyecto(idProyecto);
		}catch (Exception e){
			log.error(LOG_ERROR_RESPONSE, userLogged, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error(ERROR_LOG_RESPONSE, userLogged, Utilities.printStackTrace(e));
			throw  e;
		}
		log.info("[{}] - Validators gotten correctly for project {}",userLogged,idProyecto);
		return  validadoresList;
	}

    /**
     * Añadir los registros de validadores para un proyecto, añade los empleados que están en la lista
     * @param empleadosList lista con los empleados que deben ser validadores del proyecto
     * @param idProyecto id del proyecto al que hay que asignar los validadores
     * @param userLogged usuario que está realizando la operación
     * @throws IntranetException si no se encuentra el proyecto en cuestion en la base de datos
     */
	public void saveNewValidadores(@NotNull List<EmEmpleados> empleadosList, @NotNull Integer idProyecto,String userLogged)
			throws IntranetException{
		if (proyectoRepository.getProyectoById(idProyecto)==null){
			log.info("[{}] - Project with code {} does not exist. Can not get its validators.", userLogged,
					idProyecto);
			throw new IntranetException(PROJECT_NOT_EXIST_WHEN_SEARCH_FOR_VALIDATORS);
		}
		if (empleadosList.isEmpty()){
			log.info("[{}] - List of validators to save for project {} is empty, any validator will be register",
					userLogged,idProyecto);
			return;
		}
		PrValidadores validador;
		log.info("[{}] - Saving list of employees assigned as validators in project {}",userLogged, idProyecto);
		for (EmEmpleados empleado : empleadosList){
			validador = new PrValidadores();
			validador.setIdCiaEmpleado(empleado.getIdCiaEmpleado());
			validador.setIdProyecto(idProyecto);
			validador.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
		}

		log.info("[{}] - List of validators saved for project {}",userLogged,idProyecto);
	}

}
