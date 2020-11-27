package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.onstartup.UnidadesEjecucionOnStartupCache;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoUnidadesEjecucionDTO;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.Authority;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.entity.mantenimiento.Empleado;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.exception.IntranetInvalidParamException;
import es.futurespace.intranet.repository.mantenimiento.UnidadEjecucionRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import es.futurespace.intranet.utils.logging.FsLogManager;
import es.futurespace.intranet.utils.logging.Utilities;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
public class UnidadesEjecucionServiceImpl implements UnidadesEjecucionService {

	private static final Logger log = FsLogManager.getLogger(UnidadesEjecucionServiceImpl.class);
	private static final Logger errorLog = FsLogManager.getErrorLog();

	@Autowired
	private UnidadEjecucionRepository unidadEjecucionRepository;

	@Override
	public CtUnidadesEjecucion createUnidadEjecucion(CtUnidadesEjecucion unidadEjecucion, String trid) throws Exception {
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			log.debug("[{}] {}", trid, unidadEjecucion);
			// validacion
			String nombre = unidadEjecucion.getNombre();
			validateNombre(nombre, trid);
			log.debug("[{}] Buscando unidadEjecucion con nombre=[{}]", trid, nombre);
			if (unidadesEjecucionCache.getUnidadEjecucionByDesc(nombre) != null) {
				log.error("[{}] unidad de ejecucion con nombre[{}] ya existe. id[{}] encontrado. Lanzando {}",
						trid, nombre, unidadEjecucion.getId(), IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_ALREADY_EXISTS);
			} else if (unidadEjecucion.getIdCiaDirector() == null) {
				log.error("[{}] La unidad de ejecucion [{}] debe incluir un director. Lanzando {}",
						trid, nombre, unidadEjecucion.getId());
				throw new IntranetException(ErroresEnum.ID_CIA_DIRECTOR_NULL);
			}
			unidadEjecucion = unidadEjecucionRepository.save(unidadEjecucion);
			unidadesEjecucionCache.reconfigure();

			log.debug("[{}] CtUnidadesEjecucion = {}", trid, unidadEjecucion);
			return unidadEjecucion;
		} catch (Exception e) {
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}

	@Override
	public CtUnidadesEjecucion updateUnidadEjecucion (CtUnidadesEjecucion unidadEjecucion, String trid) throws Exception {
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			log.debug("[{}] {}", trid, unidadEjecucion);
			//validacion
			validateNombre(unidadEjecucion.getNombre(), trid);
			CtUnidadesEjecucion result = unidadesEjecucionCache.getUnidadEjecucionById(unidadEjecucion.getId());
			if (result == null) {
				log.error("[{}] Trying to update non existent CtUnidadesEjecucion. Throwing {}", trid,
						IntranetInvalidParamException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND_TO_UPDATE);
			}
			log.debug("[{}] Actualizando unidadEjecucion con id[{}]", trid, unidadEjecucion.getId());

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

			unidadEjecucion = unidadEjecucionRepository.save(result);
			unidadesEjecucionCache.reconfigure();

			log.debug("[{}] CtUnidadesEjecucion = {}", trid, unidadEjecucion);
			return unidadEjecucion;
		} catch (Exception e) {
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}

	@Override
	public List<CtUnidadesEjecucion> getUnidadesEjecucionActivasList(String trid) throws IntranetException{
		try{
			List<CtUnidadesEjecucion> unidadEjecucionActiveList = unidadEjecucionRepository.searchActives();
			log.debug("[{}] unidadEjecucionActiveList.size = {}", trid, unidadEjecucionActiveList.size());

			return unidadEjecucionActiveList;

		} catch (Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw  e;
		}
	}


	@Override
	public List<CtUnidadesEjecucion> getAllUnidadesEjecucionNoPage(String trid) throws IntranetException{
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			List<CtUnidadesEjecucion> unidadEjecucionNoPage = unidadesEjecucionCache.getAllUnidadEjecucion();
			log.debug("[{}] unidadEjecucion.size = {}", trid, unidadEjecucionNoPage.size());
			if (unidadEjecucionNoPage == null){
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return unidadEjecucionNoPage;
		} catch(Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw  e;
		}
	}

	@Override
	public List<CtUnidadesEjecucion> listUnidadesEjecucionByUserAuthority (Empleado empleado, String trid) throws IntranetException {
		try{
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			log.debug("[{}] Comprobando si el usuario tiene rol ADMIN [{}]",trid,empleado);
			Set<Authority> listUserAuthorities = empleado.getAuthorities();
			Authority autority = new Authority(AuthoritiesConstants.ADMIN);
			List<CtUnidadesEjecucion> returnList;
			log.info("[{}] {} - unidadesEjecucion [{}]", trid, RequestMethod.GET,empleado);
//			if (listUserAuthorities.contains(autority)){
				returnList	= unidadesEjecucionCache.getAllUnidadEjecucion();
//			} else {
//				returnList =  unidadEjecucionRepository.findByRol(empleado.getId());
//			}
			if (returnList == null){
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return returnList;
		} catch (Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}

	@Override
	public CtUnidadesEjecucion getUnidadEjecucionById (Integer id, String trid) throws IntranetException{
		try{

			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			//validacion
			validateId(id,trid);
			CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionById(id);
			log.debug("[{}] unidadEjecucion = ", unidadEjecucion);
			if(unidadEjecucion == null){
				log.error("[{}] unidadEjecucion con id[{}] = null. Lanzando {}", trid, id,
						IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return unidadEjecucion;
		} catch (Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}

	@Override
	public List<Integer> getAllIdsUnidadesEjecucion (String trid) throws IntranetException{
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();

			List<Integer> idsUnidadEjecucion = unidadesEjecucionCache.getAllUnidadEjecucionIdList();
			log.debug("[{}] idsUnidadEjecucion.size = {}", trid, idsUnidadEjecucion.size());
			if (idsUnidadEjecucion == null){
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			return idsUnidadEjecucion;
		} catch(Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw  e;
		}
	}

	@Override
	public CtUnidadesEjecucion findUnidadEjecucionByName(String nombre, String trid) throws IntranetException{
		try {
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			CtUnidadesEjecucion unidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionByDesc(nombre);
			if (unidadEjecucion == null) {
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND_BY_NAME);
			}
			log.debug("[{}] CtUnidadesEjecucion = {}", trid, unidadEjecucion);
			return unidadEjecucion;
		} catch (Exception e) {
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}

	@Override
	public List<CtUnidadesEjecucion> listUnidadesEjecucionByIdEmpleado (Long idEmpleado, String trid) throws IntranetException{
		try{
			//validación de Id
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			validateId(idEmpleado, trid);
			List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionCache.unidadEjecucionPosibles(idEmpleado.intValue());
			log.debug("[{}] unidadEjecucion.size = {}", trid, unidadesEjecucion.size());
			if(unidadesEjecucion.isEmpty()){
				log.error("[{}] unidadEjecucion con id[{}] = null. Lanzando {}", trid, idEmpleado,
						IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			if(log.isTraceEnabled()){
				unidadesEjecucion.forEach(e -> log.trace("[{}] {}", trid, e));
			}
			return unidadesEjecucion;
		}catch (Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}

	}

	@Override
	public List<CtUnidadesEjecucion> getUnidadesEjecucionWithouthDirector (List<Integer> idsUnidadesEjecucionConDirector,
																		   String trid ) throws  IntranetException{
		try{
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			List<CtUnidadesEjecucion> unidadesEjecucion = unidadesEjecucionCache.unidadEjecucionNotPosibles(idsUnidadesEjecucionConDirector);
			log.debug("[{}] unidadesEjecucion.size = {}", trid, unidadesEjecucion.size());
			if(unidadesEjecucion.isEmpty()){
				log.error("[{}] unidadesEjecucion con id[{}] = null. Lanzando {}",idsUnidadesEjecucionConDirector, trid,
						IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			if(log.isTraceEnabled()){
				unidadesEjecucion.forEach(e -> log.trace("[{}] {}", trid, e));
			}
			return unidadesEjecucion;
		}catch (Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}


	@Override
	public CtUnidadesEjecucion deleteUnidadEjecucion (Integer idUnidadEjecucion, String trid) throws Exception {
		try{
			//validación
			UnidadesEjecucionOnStartupCache unidadesEjecucionCache = UnidadesEjecucionOnStartupCache.getInstance();
			CtUnidadesEjecucion deleteUnidadEjecucion = unidadesEjecucionCache.getUnidadEjecucionById(idUnidadEjecucion);
			if (deleteUnidadEjecucion == null) {
				log.error("[{}] Intentando dar de baja una CtUnidadesEjecucion con id[{}] no existente. Lanzando {}",
						trid, idUnidadEjecucion, IntranetException.class.getSimpleName());
				throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
			}
			log.debug("[{}] Dando de baja CtUnidadesEjecucion con id[{}]", trid, idUnidadEjecucion);

			deleteUnidadEjecucion.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
			deleteUnidadEjecucion.setFechaBaja(new Date(System.currentTimeMillis()));
            deleteUnidadEjecucion = unidadEjecucionRepository.saveAndFlush(deleteUnidadEjecucion);
			unidadesEjecucionCache.reconfigure();
		   log.debug("[{}] CtUnidadesEjecucion con id[{}] dada de baja. Usuario_modificacion=[{}], fBaja=[{}]", trid,
				   idUnidadEjecucion,deleteUnidadEjecucion.getIdCiaUsuarioBaja(), deleteUnidadEjecucion.getFechaBaja());
			return deleteUnidadEjecucion;
		} catch (Exception e){
			log.error("[{}] {} : {}", trid, e.getClass().getSimpleName(), e.getMessage());
			errorLog.error("[{}] - {}", trid, Utilities.printStackTrace(e));
			throw e;
		}
	}

	@Override
	public EmpleadoUnidadesEjecucionDTO findEmpleadoPM(UnidadesEjecucionDTO u, String trid){
		Integer idPM = u.getIdCiaPM();
		Object [] empleado= unidadEjecucionRepository.findPMorDirector(idPM);
		return new EmpleadoUnidadesEjecucionDTO(empleado);
	}

	@Override
	public EmpleadoUnidadesEjecucionDTO findEmpleadoDirector(UnidadesEjecucionDTO u, String trid) {
		Integer idDirector = u.getIdCiaDirector();
		Object [] empleado =  unidadEjecucionRepository.findPMorDirector(idDirector);
		return new EmpleadoUnidadesEjecucionDTO(empleado);
	}

	@Override
	public List<UnidadesEjecucionDTO> setEmpleados (List<CtUnidadesEjecucion> unidadesEjecucion, String trid){

		List<UnidadesEjecucionDTO>unidadesEjecucionDTOList = new ArrayList<>();

		for (CtUnidadesEjecucion uE: unidadesEjecucion){
			unidadesEjecucionDTOList.add(new UnidadesEjecucionDTO(uE));
		}

		for (UnidadesEjecucionDTO u: unidadesEjecucionDTOList) {
			u.setEmpleadoDirector(findEmpleadoDirector(u,trid));
			if(u.getIdCiaPM()!=null){
				u.setEmpleadoPM(this.findEmpleadoPM(u,trid));
			}
		}

		return unidadesEjecucionDTOList;
	}

	public void validateNombre(String nombre, String trid) throws IntranetException{
		log.debug("[{}] Validando nombre [{}]",trid, nombre);
		if (nombre == null) {
			log.error("[{}] El campo nombre no esta especificado. Lanzando {}", trid,
					IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.NAME_NULL);
		}
	}

	private void validateId(Long id, String trid) throws IntranetException{
		log.debug("[{}] Validando id [{}]",trid, id);
		if(id <= 0){
			log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", trid, IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
		}
	}

	private void validateId(Integer id, String trid) throws IntranetException{
		log.debug("[{}] Validando id [{}]",trid, id);
		if(id <= 0){
			log.error("[{}] El campo id no puede ser menor que 0. Lanzando {}", trid, IntranetInvalidParamException.class.getSimpleName());
			throw new IntranetException(ErroresEnum.EU_NOT_FOUND);
		}
	}
}


