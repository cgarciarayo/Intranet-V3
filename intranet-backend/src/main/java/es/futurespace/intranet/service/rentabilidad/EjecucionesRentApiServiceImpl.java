package es.futurespace.intranet.service.rentabilidad;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesTentApiMapper;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRentApiRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Transactional
@Log4j2
public class EjecucionesRentApiServiceImpl implements EjecucionesRentApiService{

    private final EjecucionesRentApiRepository repository;
    private final RtEjecucionesTentApiMapper ejecucionesMapper;
    private final ObjectMapper objectMapper;
    private static final String[] CAMPOS_IGNORADOS = {"idEjecucion", "fechaAlta", "idCiaUsuarioAlta", "fechaModi", "idCiaUsuarioModi"};


    public EjecucionesRentApiServiceImpl(EjecucionesRentApiRepository repository, RtEjecucionesTentApiMapper ejecucionesMapper, ObjectMapper objectMapper) {
        this.repository = repository;
        this.ejecucionesMapper = ejecucionesMapper;
        this.objectMapper = objectMapper;
    }

    //Transformación del DTO
    public RtEjecucionesRentApiDTO mapEjecucionesDTO(RtEjecucionesRent ejecucionesRent){
        RtEjecucionesRentApiDTO devolucion = new RtEjecucionesRentApiDTO(ejecucionesRent.getIdEjecucion(),
                                                                        ejecucionesRent.getIdProyecto(),
                                                                        ejecucionesRent.getIdTipoCalculoRentabilidad(),
                                                                        ejecucionesRent.getMes(),
                                                                        ejecucionesRent.getValor(),
                                                                        ejecucionesRent.getFechaAlta(),
                                                                        ejecucionesRent.getIdCiaUsuarioAlta(),
                                                                        ejecucionesRent.getFechaModi(),
                                                                        ejecucionesRent.getIdCiaUsuarioModi(),
                                                                        ejecucionesRent.getEditable());

        return devolucion;
    }

    //--Lectura de datos

    @Override
    public List<RtEjecucionesRentApiDTO> getAllEjecuciones() {
        return this.repository.findAll().stream().map(ejecucionesMapper).collect(Collectors.toList());
    }

    @Override
    public Page<RtEjecucionesRentApiDTO> getAllEjecucionesPageable(Integer page, Integer size){
        Pageable pageable = PageRequest.of(page, size);
        return this.repository.findAll(pageable).map(ejecucionesMapper);
    }

    //Por id de EJECUCION
    @Override
    public RtEjecucionesRent getEjecucionById(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            RtEjecucionesRent ejecucion =this.repository.findByIdEjecucion(id);

            if (ejecucion == null) {
                log.warn("No se encontró ejecución con id {}", id);
                throw new IntranetException("Ejecución no encontrada con ID: " + id);
            }

            return ejecucion;
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id de PROYECTO
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByIdProyecto(Integer id, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByIdProyecto(id, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id de tipo de rentabilidad
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByIdRentabilidad(Integer page, Integer size,Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {
            Pageable pageable = PageRequest.of(page, size);
            return this.repository.findByIdTipoCalculoRentabilidad(pageable, id).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByIdCiaAlta(Integer id, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByIdCiaUsuarioAlta(id, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByIdCiaModi(Integer id, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByIdCiaUsuarioModi(id, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAlta(Date inicio, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();

            return this.repository.findByFechaAltaAnioMesDia(inicio, fin, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta posterior a la introducida
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPosterior(Date inicio, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByFechaAltaPosterior(inicio, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta posterior a la introducida y su id de alta
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaIdCiaAlta(Date inicio,Integer idCiaAlta, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByFechaAltaAndIdAlta(inicio,idCiaAlta, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta previa a la introducida
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPrevia(Date inicio, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByFechaAltaPrevia(inicio, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModi(Date inicio, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();

            return this.repository.findByFechaModiAnioMesDia(inicio, fin, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion posterior a la introducida
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPosterior(Date inicio, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByFechaModiPosterior(inicio, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion previa a la introducida
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPrevia(Date inicio, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByFechaModiPrevia(inicio, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta posterior a la introducida y su id de alta
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByFechaModiIdCiaModi(Date inicio,Integer idCiaModi, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        Pageable pagina = PageRequest.of(page,size);

        try {

            return this.repository.findByFechaModiAndIdModi(inicio,idCiaModi, pagina).map(ejecucionesMapper);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //--Escritura
    @Override
    public ResponseEntity<RtEjecucionesRent> publicarEjecucion(RtEjecucionesRent ejecucionesRent, Integer idCiaAlta) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            Date hoy = new Date();

            ejecucionesRent.setIdCiaUsuarioAlta(idCiaAlta);
            ejecucionesRent.setFechaAlta(hoy);
            ejecucionesRent.setFechaModi(null);
            ejecucionesRent.setIdCiaUsuarioModi(null);

           RtEjecucionesRent ejecucion = this.repository.save(ejecucionesRent);

            return new ResponseEntity<>(ejecucion, HttpStatus.OK);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @Override
    public ResponseEntity<RtEjecucionesRent> patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            RtEjecucionesRent oldEjecucion = repository.findById(id).orElseThrow();

            // Aplicar cambios en los campos permitidos
            for (String campo : CAMPOS_IGNORADOS) {
                updates.remove(campo);
            }
            objectMapper.updateValue(oldEjecucion, updates);

            oldEjecucion.setIdCiaUsuarioModi(userModi);
            oldEjecucion.setFechaModi(new Date());


            RtEjecucionesRent ejecucionModificada = this.repository.save(oldEjecucion);
            return new ResponseEntity<>(ejecucionModificada, HttpStatus.OK);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }


    @Override
    public Page<RtEjecucionesRentApiDTO> updatePorIdYFecha(RtEjecucionesRentApiDTO ejecucionModificar, Integer id, Date fecha, Integer idModi) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date fechaModi = new Date();

            int filasModificadas = this.repository.updateByIdAndFecha(idModi, fechaModi, id, fecha, ejecucionModificar);
            Pageable pagina = PageRequest.of(0,20);
            if(filasModificadas>0) return this.repository.findByFechaAltaAndIdAlta(fecha,id, pagina).map(ejecucionesMapper);

            log.warn("No se encontró ejecución con id {} y fecha {}", id, fecha);
            throw new IntranetException("Ejecución no encontrada con ID: " + id + " y fecha " + fecha);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

}
