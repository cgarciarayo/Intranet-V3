package es.futurespace.intranet.service.proyectos;

import es.futurespace.intranet.entity.proyectos.EquipoTrabajoId;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.proyectos.PrValidadores;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.repository.proyectos.ValidadoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.service.mantenimiento.EmpleadosServiceImpl;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import javax.inject.Inject;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ValidadoresServiceImpl implements ValidadoresService{

	// Constantes de clase
	private static final Logger log = LogManager.getLogger(EmpleadosServiceImpl.class);
	private static final Logger errorLog = FsLogManager.getErrorLog();
	private static final String LOG_ERROR_RESPONSE = "[{}] {} : {}";
	private static final String ERROR_LOG_RESPONSE = "[{}] - {}";

	@Inject
	private ValidadoresRepository validadoresRepository;

	@Inject
	private ProyectoRepository proyectoRepository;

	@Inject
	private EmpleadosRepository empleadosRepository;

	/**
	 * Método que edita los validadores de un proyecto
	 * @param validadores validadores que se quieren añadir a un proyecto
	 * @param userLoggedIn Datos del usuario que realiza la acción
	 * @throws IntranetException
	 */
	public void setValidador( List<PrValidadores> validadores,String userLoggedIn) throws IntranetException {
		try {
		if(validadores.size() != 0){
			for(PrValidadores validador: validadores){
				validateValidador(validador,userLoggedIn);
				validador.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
				PrValidadores result = validadoresRepository.save(validador);
				System.err.println(result);
			}
		}
		}catch (Exception e) {
			log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
			errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * metodo que borra los validadores del proyecto
	 * @param validadores validadores que se desean borrar
	 * @param userLoggedIn Datos del usuario que realiza la acción
	 * @throws IntranetException
	 */
    public void deleteValidadores(List<PrValidadores> validadores,String userLoggedIn) throws IntranetException  {
		try {
			for (PrValidadores validador : validadores) {
				validateValidador(validador, userLoggedIn);
				validadoresRepository.delete(validador);
			}
		}catch (Exception e) {
			log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
			errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
			throw e;
		}
    }

	/**
	 * Metodo que obtiene los validadores en función del proyecto que se desee consultar
	 * @param idProyecto id del proyecto
	 * @param userLoggedIn Datos del usuario que realiza la acción
	 * @return una lista con los validadores del proyecto, y en caso de estar vacía, una lista vacía
	 */
    public List<PrValidadores> getValidador(Integer idProyecto,String userLoggedIn) throws IntranetException {
    	try {
			validateIdProyecto(idProyecto, userLoggedIn);
			List<PrValidadores> lista = validadoresRepository.findByIdProyecto(idProyecto);
			return lista;
		}catch (Exception e) {
			log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
			errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
			throw e;
		}
    }

	/**
	 * Metodo que obtiene un validador en función del id del proyecto
	 * @param idProyecto id del proyecto
	 * @param userLoggedIn Datos del usuario que realiza la acción
	 * @return el validador que se busca
	 * @throws IntranetException
	 */
	public PrValidadores getValidadorById(Integer idProyecto,String userLoggedIn) throws IntranetException {
    	try{
    		validateIdProyecto(idProyecto, userLoggedIn);
			PrValidadores validador = validadoresRepository.findValidadorById(idProyecto);
			return validador;
		}catch (Exception e) {
			log.error(LOG_ERROR_RESPONSE, SecurityUtils.getCurrentUserLogin(), e.getClass().getSimpleName(), e.getMessage());
			errorLog.error(ERROR_LOG_RESPONSE, SecurityUtils.getCurrentUserLogin(), Utilities.printStackTrace(e));
			throw e;
		}
	}
///////////////////////VALIDACIONES\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\º
		private void validateValidador(PrValidadores validadores,String userLoggedIn)  throws IntranetException{
			Date fechaInicio=validadores.getFechaInicio();
			Date fechaFin=validadores.getFechaFin();
			EquipoTrabajoId equipoTrabajoId=validadores.getEpid();
			if(fechaInicio == null){
				log.error("[{}] fechaInicio is null. Throwing {}",
						userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.FECHA_INICIO_NULL);
			}
			if(fechaFin == null){
				log.error("[{}] fechaFin is null. Throwing {}",
						userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.FECHA_FIN_NULL);
			}
			validateIdCiaEmpleado(equipoTrabajoId.getEmpleado().getIdCiaEmpleado(),userLoggedIn);
			validateIdProyecto(equipoTrabajoId.getProyecto().getId(),userLoggedIn);
		}
		private void validateIdProyecto(Integer idProyecto,String userLoggedIn) throws IntranetException{
    		List<Integer> proyectos= proyectoRepository.findAllIdsProyecto();
			if(!proyectos.contains(idProyecto)){
				log.error("[{}] idProyecto is not valid. Throwing {}",
						userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.INVALID_ID_PROYECT);
			}
			if (idProyecto == null) {
				log.error("[{}] idProyecto is null. Throwing {}",
						userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.INVALID_ID_PROYECT);

			}
		}
	private void validateIdCiaEmpleado(Integer idCiaEmpleado,String userLoggedIn) throws IntranetException{
		if(idCiaEmpleado==null){
			log.error("[{}] idCiaEmpleado is null. Throwing {}",
					userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
		}
		if(empleadosRepository.findByIdCiaEmpleado(idCiaEmpleado) ==null){
			log.error("[{}] idCiaEmpleado is not valid. Throwing {}",
					userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.INVALID_ID_EMPLOYEE);
		}
	}
}
