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

            return this.repository.findByIdEjecucion(id);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id de PROYECTO
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByIdProyecto(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdProyecto(id).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id de tipo de rentabilidad
    @Override
    public Page<RtEjecucionesRentApiDTO> getEjecucionByIdRentabilidad(Integer page, Integer size,Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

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
    public List<RtEjecucionesRentApiDTO> getEjecucionByIdCiaAlta(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdCiaUsuarioAlta(id).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByIdCiaModi(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdCiaUsuarioModi(id).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaAlta(Date inicio) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();

            return this.repository.findByFechaAltaAnioMesDia(inicio, fin).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta posterior a la introducida
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPosterior(Date inicio) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByFechaAltaPosterior(inicio).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta previa a la introducida
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaAltaPrevia(Date inicio) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByFechaAltaPrevia(inicio).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaModi(Date inicio) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();

            return this.repository.findByFechaModiAnioMesDia(inicio, fin).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion posterior a la introducida
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPosterior(Date inicio) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByFechaModiPosterior(inicio).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion previa a la introducida
    @Override
    public List<RtEjecucionesRentApiDTO> getEjecucionByFechaModiPrevia(Date inicio) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByFechaModiPrevia(inicio).stream().map(ejecucionesMapper).collect(Collectors.toList());

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //--Escritura
    @Override
    public ResponseEntity<String> publicarEjecucion(RtEjecucionesRent ejecucionesRent, Integer idCiaAlta) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            Date hoy = new Date();

            ejecucionesRent.setIdCiaUsuarioAlta(idCiaAlta);
            ejecucionesRent.setFechaAlta(hoy);
            ejecucionesRent.setFechaModi(null);
            ejecucionesRent.setIdCiaUsuarioModi(null);

            this.repository.save(ejecucionesRent);
            return new ResponseEntity<>("Ejecución creada", HttpStatus.OK);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error");
        }
    }

    @Override
    public ResponseEntity<String> patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException, JsonMappingException {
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


            this.repository.save(oldEjecucion);
            return new ResponseEntity<>("Ejecución creada", HttpStatus.OK);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error");
        }
    }

}
