package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.UnidadesEjecucionOnStartupCache;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoUnidadesEjecucionDTO;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Clase que implementa interfaz UnidadesEjecucionService para la gestion de operaciones relativas a Unidades de Ejecucion
 */
@Service
public class UnidadesEjecucionServiceImpl implements UnidadesEjecucionService {

	private static final Logger log = FsLogManager.getLogger(UnidadesEjecucionServiceImpl.class);
	private static final Logger errorLog = FsLogManager.getErrorLog();

	@Autowired
	private UnidadEjecucionRepository unidadEjecucionRepository;

	/**
	 * Metodo para dar de alta una nueva unidad de ejecucion
	 * @param unidadEjecucion Unidad de ejecucion a insertar en Base de Datos
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la unidad de ejecucion dada de alta
	 * @throws Exception en el caso de que no se pueda dar de alta
	 */
	@Override
	public CtUnidadesEjecucion createUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws Exception {
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			log.debug("[{}] {}", userLoggedIn, unidadEjecucion);
			// validacion
			String nombre = unidadEjecucion.getNombre();
			validateNombre(nombre, userLoggedIn);
			log.debug("[{}] Buscando unidadEjecucion con nombre=[{}]", userLoggedIn, nombre);
			if (unidadesEjecucionCache.getUnidadEjecucionByDesc(nombre) != null) {
				log.error("[{}] unidad de ejecucion con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
						userLoggedIn, nombre, unidadEjecucion.getId(), IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_ALREADY_EXISTS);
			} else if (unidadEjecucion.getIdCiaDirector() == null) {
				log.error("[{}] La unidad de ejecucion [{}] debe incluir un director. Lanzando {}",
						userLoggedIn, nombre, unidadEjecucion.getId());
				throw new IntranetException(ErroresEnum.ID_CIA_DIRECTOR_NULL);
			}
			unidadEjecucion = unidadEjecucionRepository.save(unidadEjecucion);
			unidadesEjecucionCache.reconfigure();

			log.debug("[{}] CtUnidadesEjecucion = {}", userLoggedIn, unidadEjecucion);
			return unidadEjecucion;
		} catch (Exception e) {
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo para actualizar una unidad de ejecucion
	 * @param unidadEjecucion CtUnidadesEjecucion para actualizar en Base de datos
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la unidad de ejecucion actualizada
	 * @throws Exception en el caso de que no se pueda modificar
	 */
	@Override
	public CtUnidadesEjecucion updateUnidadEjecucion (CtUnidadesEjecucion unidadEjecucion, String userLoggedIn) throws Exception {
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			log.debug("[{}] {}", userLoggedIn, unidadEjecucion);
			//validacion
			validateNombre(unidadEjecucion.getNombre(), userLoggedIn);
			CtUnidadesEjecucion result = unidadesEjecucionCache.getUnidadEjecucionById(unidadEjecucion.getId());
			if (result == null) {
				log.error("[{}] Trying to update non existent CtUnidadesEjecucion. Throwing {}", userLoggedIn,
						IntranetInvalidParamException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND_TO_UPDATE);
			}
			log.debug("[{}] Actualizando unidadEjecucion con id[{}]", userLoggedIn, unidadEjecucion.getId());

			if(!unidadEjecucion.getNombre().equals(result.getNombre())){
				result.setNombre(unidadEjecucion.getNombre());
			}
			if (!unidadEjecucion.getIdCiaDirector().equals(result.getIdCiaDirector())){
				result.setIdCiaDirector(unidadEjecucion.getIdCiaDirector());
			}
			if(unidadEjecucion.getIdCiaPM() == null ||!unidadEjecucion.getIdCiaPM().equals(result.getIdCiaPM())){
				result.setIdCiaPM(unidadEjecucion.getIdCiaPM());
			}

			//insertamos última fecha de modificación y el usuario que la está realizando
			result.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());

			//unidadEjecucion = unidadEjecucionRepository.save(result);
			unidadEjecucionRepository.updateUnidadEjecucion(result.getId(), result.getNombre(),
					result.getIdCiaDirector(), result.getIdCiaPM(), result.getIdCiaUsuarioModi());
			unidadesEjecucionCache.reconfigure();
			Optional<CtUnidadesEjecucion> unidadEjecucionReturn = unidadEjecucionRepository.findById(result.getId());

			log.debug("[{}] CtUnidadesEjecucion = {}", userLoggedIn, unidadEjecucion);
			return unidadEjecucionReturn.orElseGet(CtUnidadesEjecucion::new);
		} catch (Exception e) {
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo que obtiene todas las unidades de ejecucion activas
	 * @param userLoggedIn String con el usuario logado
	 * @return listado de objetos CtUnidadesEjecucion con las unidades de ejecucion activas
	 * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion activas
	 */
	@Override
	public List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList(String userLoggedIn) throws IntranetException{
		try{
			List<CtUnidadesEjecucion> unidadEjecucionActiveList = unidadEjecucionRepository.searchActives();
			log.debug("[{}] unidadEjecucionActiveList.size = {}", userLoggedIn, unidadEjecucionActiveList.size());

			return unidadEjecucionActiveList;

		} catch (Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw  e;
		}
	}

	/**
	 * Metodo que obtiene una lista con todos las unidades de ejecucion en formato no pageable
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la lista de CtUnidadesEjecucion
	 * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
	 */
	@Override
	public List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage(String userLoggedIn) throws IntranetException{
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			List<CtUnidadesEjecucion> unidadEjecucionNoPage = unidadesEjecucionCache.getAllUnidadEjecucion();
			log.debug("[{}] unidadEjecucion.size = {}", userLoggedIn, unidadEjecucionNoPage.size());
			if (unidadEjecucionNoPage == null){
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return unidadEjecucionNoPage;
		} catch(Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw  e;
		}
	}

	/**
	 * Metodo que obtiene una lista de Unidades Ejecucion con comprobación de si el usuario es ADMIN
	 * @param empleado empleado sobre el que se realiza la busqueda
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la lista de CtUnidadesEjecucion
	 * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
	 */
	@Override
	public List<CtUnidadesEjecucion> listUnidadesEjecucionByUserAuthority (Empleado empleado, String userLoggedIn) throws IntranetException {
		try{
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			log.debug("[{}] Comprobando si el usuario tiene rol ADMIN [{}]",userLoggedIn,empleado);
			List<CtUnidadesEjecucion> returnList;
			log.info("[{}] {} - unidadesEjecucion [{}]", userLoggedIn, RequestMethod.GET,empleado);
			returnList	= unidadesEjecucionCache.getAllUnidadEjecucion();

			if (returnList == null){
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return returnList;
		} catch (Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo que recupera una unidad de ejecucion a partir de su id
	 * @param id id a partir del que realizar la busqueda de unidad de ejecucion
	 * @param userLoggedIn String con el usuario logado
	 * @return objeto CtUnidadesEjecucion con la informacion de la unidad de dejecucion solicitada
	 * @throws IntranetException en el caso de que no pueda recuperarse la unidad de eejcucion
	 */
	@Override
	public CtUnidadesEjecucion getUnidadEjecucionById (Integer id, String userLoggedIn) throws IntranetException{
		try{

			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			//validacion
			validateId(id, userLoggedIn);
			CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionById(id);
			log.debug("[{}] unidadEjecucion = ", unidadEjecucion);
			if(unidadEjecucion == null){
				log.error("[{}] unidadEjecucion con id[{}] = null. Lanzando {}", userLoggedIn, id,
						IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return unidadEjecucion;
		} catch (Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo que obtiene todos los id de unidades de ejecucion
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la lista de id
	 * @throws IntranetException en el caso de que no puedan recuperarse los id
	 */
	@Override
	public List<Integer> getAllIdsUnidadesEjecucion (String userLoggedIn) throws IntranetException{
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			List<Integer> idsUnidadEjecucion = unidadesEjecucionCache.getAllUnidadEjecucionIdList();
			log.debug("[{}] idsUnidadEjecucion.size = {}", userLoggedIn, idsUnidadEjecucion.size());
			if (idsUnidadEjecucion == null){
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return idsUnidadEjecucion;
		} catch(Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw  e;
		}
	}

	/**
	 * Metodo que obtiene una unidad de ejecucion a partir de su nombre
	 * @param nombre nombre sobre el que realizar la busqueda de unidades de ejecucion
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return objeto CtUnidadesEjecucion con la informacion de la unidad de ejecucion solicitada
	 * @throws IntranetException en el caso de que no pueda recuperarse la unidad de ejecucion
	 */
	@Override
	public CtUnidadesEjecucion findUnidadEjecucionByName(String nombre, String userLoggedIn) throws IntranetException{
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionByDesc(nombre);
			if (unidadEjecucion == null) {
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND_BY_NAME);
			}
			log.debug("[{}] CtUnidadesEjecucion = {}", userLoggedIn, unidadEjecucion);
			return unidadEjecucion;
		} catch (Exception e) {
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo que obtiene una lista con todas las unidades de ejecucion de un empleado
	 * @param idEmpleado id del empleado
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la lista de CtUnidadesEjecucion
	 * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
	 */
	@Override
	public List<CtUnidadesEjecucion> listUnidadesEjecucionByIdEmpleado (Long idEmpleado, String userLoggedIn) throws IntranetException{
		try{
			//validación de Id
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			validateId(idEmpleado, userLoggedIn);
			List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionCache.unidadEjecucionPosibles(idEmpleado.intValue());
			log.debug("[{}] unidadEjecucion.size = {}", userLoggedIn, unidadesEjecucion.size());
			if(unidadesEjecucion.isEmpty()){
				log.error("[{}] unidadEjecucion con id[{}] = null. Lanzando {}", userLoggedIn, idEmpleado,
						IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			if(log.isTraceEnabled()){
				unidadesEjecucion.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
			}
			return unidadesEjecucion;
		}catch (Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}

	}

	/**
	 * Metodo que obtiene una lista de unidades de ejecucion sin director
	 * @param idsUnidadesEjecucionConDirector listado de id de unidades de ejecucion con director
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la lista de CtUnidadesEjecucion
	 * @throws IntranetException en el caso de que no pueda recuperarse el listado de unidades de ejecucion
	 */
	@Override
	public List<CtUnidadesEjecucion> getUnidadesEjecucionWithouthDirector (List<Integer> idsUnidadesEjecucionConDirector,
																		   String userLoggedIn ) throws  IntranetException{
		try{
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionCache.unidadEjecucionNotPosibles(idsUnidadesEjecucionConDirector);
			log.debug("[{}] unidadesEjecucion.size = {}", userLoggedIn, unidadesEjecucion.size());
			if(unidadesEjecucion.isEmpty()){
				log.error("[{}] unidadesEjecucion con id[{}] = null. Lanzando {}",idsUnidadesEjecucionConDirector, userLoggedIn,
						IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			if(log.isTraceEnabled()){
				unidadesEjecucion.forEach(e -> log.trace("[{}] {}", userLoggedIn, e));
			}
			return unidadesEjecucion;
		}catch (Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo para dar de baja de manera logica una Unidad de Ejecucion
	 * @param idUnidadEjecucion id de la unidad de ejeecucion a dar de baja
	 * @param userLoggedIn usuario persistido en sesion (usuario logeado)
	 * @return la unidad de ejecucion dada de baja
	 * @throws Exception en el caso de que no se pueda dar de baja la unidad de ejecucion
	 */
	@Override
	public CtUnidadesEjecucion deleteUnidadEjecucion (Integer idUnidadEjecucion, String userLoggedIn) throws Exception {
		try{
			//validación
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			CtUnidadesEjecucion deleteUnidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionById(idUnidadEjecucion);
			if (deleteUnidadEjecucion == null) {
				log.error("[{}] Intentando dar de baja una CtUnidadesEjecucion con id[{}] no existente. Lanzando {}",
						userLoggedIn, idUnidadEjecucion, IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			log.debug("[{}] Dando de baja CtUnidadesEjecucion con id[{}]", userLoggedIn, idUnidadEjecucion);

			deleteUnidadEjecucion.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
			deleteUnidadEjecucion.setFechaBaja(new Date(System.currentTimeMillis()));
            deleteUnidadEjecucion = unidadEjecucionRepository.saveAndFlush(deleteUnidadEjecucion);
			unidadesEjecucionCache.reconfigure();
		   log.debug("[{}] CtUnidadesEjecucion con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]", userLoggedIn,
				   idUnidadEjecucion,deleteUnidadEjecucion.getIdCiaUsuarioBaja(), deleteUnidadEjecucion.getFechaBaja());
			return deleteUnidadEjecucion;
		} catch (Exception e){
			log.error("[{}] {} : {}", userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", userLoggedIn, Utilities.printStackTrace(e));
			throw e;
		}
	}

	/**
	 * Metodo que encuentra el empleado PM de una unidad de ejecucion
	 * @param userLoggedIn String con el usuario logado
	 * @return listado de objetos EmpleadoUnidadesEjecucionDTO de la consulta
	 * @throws IntranetException en el caso de que no pueda recuperarse el empleado
	 */
	@Override
	public EmpleadoUnidadesEjecucionDTO findEmpleadoPM(UnidadesEjecucionDTO u, String userLoggedIn){
		Integer idPM = u.getIdCiaPM();
		Object [] empleado= unidadEjecucionRepository.findPMorDirector(idPM);
		return new EmpleadoUnidadesEjecucionDTO(empleado);
	}

	/**
	 * Metodo que obtiene el empleado ddirector de una unidad de ejecucion
	 * @param u objeto UnidadesEjecucionDTO con la informacion de la unidad de ejecucion
	 * @param userLoggedIn String con el usuario logado
	 * @return objeto EmpleadoUnidadesEjecucionDTO con la informacion del empleado director
	 * @throws IntranetException en el caso de que no pueda recuperarse el empleado director
	 */
	@Override
	public EmpleadoUnidadesEjecucionDTO findEmpleadoDirector(UnidadesEjecucionDTO u, String userLoggedIn) {
		Integer idDirector = u.getIdCiaDirector();
		Object [] empleado =  unidadEjecucionRepository.findPMorDirector(idDirector);
		return new EmpleadoUnidadesEjecucionDTO(empleado);
	}

	/**
	 * Metodo que setea la informacion completa del empleado director y PM (si existe) en la unidad de ejecucion
	 * a partir de los campos idEmpleado
	 * @param unidadesEjecucion listado de CtUnidadesEjecucion con los campos de director y PM a incluir
	 * @param userLoggedIn String con el usuario logado
	 * @return listado de objetos UnidadesEjecucionDTO con los empleados añadidos
	 */
	@Override
	public List<UnidadesEjecucionDTO> setEmpleados (List<CtUnidadesEjecucion> unidadesEjecucion, String userLoggedIn){

		List<UnidadesEjecucionDTO>unidadesEjecucionDTOList = new ArrayList<>();

		for (CtUnidadesEjecucion uE: unidadesEjecucion){
			unidadesEjecucionDTOList.add(new UnidadesEjecucionDTO(uE));
		}

		for (UnidadesEjecucionDTO u: unidadesEjecucionDTOList) {
			u.setEmpleadoDirector(findEmpleadoDirector(u,userLoggedIn));
			if(u.getIdCiaPM()!=null){
				u.setEmpleadoPM(this.findEmpleadoPM(u,userLoggedIn));
			}
		}

		return unidadesEjecucionDTOList;
	}

	/**
	 * Metood auxiliar que valida que el nombre a asignar no este vacio y no supere la longitud maxima
	 * @param nombre
	 * @param userLoggedIn
	 * @throws IntranetException
	 */
	private void validateNombre(String nombre, String userLoggedIn) throws IntranetException{
		log.debug("[{}] Validando nombre [{}]",userLoggedIn, nombre);
		if (nombre == null) {
			log.error("[{}] El campo nombre no esta especificado. Lanzando {}", userLoggedIn,
					IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.NAME_NULL);
		}
		if (nombre.length() > 60){
			log.error("[{}] El campo nombre supera la longitud maxima establecida. Lanzando {}", userLoggedIn,
					IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.MAX_LENGTH_FIELD_EXCEEDED);
		}
	}

	/**
	 * Metodo auxiliar que valida el campo id de tipo Long para el empleado
	 * @param id
	 * @param userLoggedIn
	 * @throws IntranetException
	 */
	private void validateId(Long id, String userLoggedIn) throws IntranetException{
		log.debug("[{}] Validando id [{}]",userLoggedIn, id);
		if(id <= 0){
			log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
		}
	}

	/**
	 * Metodo auxiliar que valida el campo id de tipo Integer de la unidad de ejecucion
	 * @param id
	 * @param userLoggedIn
	 * @throws IntranetException
	 */
	private void validateId(Integer id, String userLoggedIn) throws IntranetException{
		log.debug("[{}] Validando id [{}]",userLoggedIn, id);
		if(id <= 0){
			log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", userLoggedIn, IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
		}
	}
}


