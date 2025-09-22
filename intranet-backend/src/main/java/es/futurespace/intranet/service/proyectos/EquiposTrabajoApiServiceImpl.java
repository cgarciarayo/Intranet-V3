package es.futurespace.intranet.service.proyectos;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.futurespace.intranet.dto.proyectos.PrEquiposTrabajoApiDTO;
import es.futurespace.intranet.dto.proyectos.PrEquiposTrabajoApiMapper;
import es.futurespace.intranet.dto.rentabilidad.RtEjecucionesRentApiDTO;
import es.futurespace.intranet.entity.proyectos.PrEquiposTrabajo;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.proyectos.EquiposTrabajoApiRepository;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class EquiposTrabajoApiServiceImpl implements  EquiposTrabajoApiService{
    private ProyectoRepository proyectoRepository;
    private EquiposTrabajoApiRepository equiposTrabajoApiRepository;
    private PrEquiposTrabajoApiMapper prEquiposTrabajoApiMapper;
    private static final String[] CAMPOS_IGNORADOS = {"idEjecucion", "fechaAlta", "idCiaUsuarioAlta", "fechaModi", "idCiaUsuarioModi"};
    private final ObjectMapper objectMapper;

    public EquiposTrabajoApiServiceImpl(ProyectoRepository proyectoRepository, EquiposTrabajoApiRepository equiposTrabajoApiRepository, PrEquiposTrabajoApiMapper prEquiposTrabajoApiMapper, ObjectMapper objectMapper) {
        this.proyectoRepository = proyectoRepository;
        this.equiposTrabajoApiRepository = equiposTrabajoApiRepository;
        this.prEquiposTrabajoApiMapper = prEquiposTrabajoApiMapper;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Page<PrEquiposTrabajoApiDTO> findAll(Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            Pageable pageable = PageRequest.of(page, size);
            return this.equiposTrabajoApiRepository.findAll(pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
         }
    }

    @Override
    public PrEquiposTrabajo findByIdEquipoTrabajo(Integer id) throws  IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            return this.equiposTrabajoApiRepository.findByIdEquipoTrabajo(id);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public Page<PrEquiposTrabajoApiDTO> findByIdCiaEmpleado(Integer id, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            Pageable pageable = PageRequest.of(page, size);
            return this.equiposTrabajoApiRepository.findByIdCiaEmpleado(id, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public Page<PrEquiposTrabajoApiDTO> findByIdProyecto(Integer id, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            Pageable pageable = PageRequest.of(page, size);
            return this.equiposTrabajoApiRepository.findByIdProyecto(id, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fechas previas o posteriores de alta y modificacion
    //Por fecha de alta e id de usuario alta
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaAltaAndIdAlta(Date fecha, Integer idCiaUsuarioAlta, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            Pageable pageable = PageRequest.of(page, size);
            return this.equiposTrabajoApiRepository.findByFechaAltaAndIdAlta(fecha, idCiaUsuarioAlta, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha de modi e id de usuario modi
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiAndIdModi(Date fecha, Integer idCiaUsuarioModi, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try{
            Pageable pageable = PageRequest.of(page, size);
            return this.equiposTrabajoApiRepository.findByFechaModiAndIdModi(fecha, idCiaUsuarioModi, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha de alta
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaAlta(Date fecha, Integer page, Integer size) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            Calendar cal = Calendar.getInstance();
            cal.setTime(fecha);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();
            return this.equiposTrabajoApiRepository.findByFechaAlta(fecha,fin , pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha de modi
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaModi(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            Calendar cal = Calendar.getInstance();
            cal.setTime(fecha);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();
            return this.equiposTrabajoApiRepository.findByFechaModi(fecha,fin , pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Posterior fecha de alta
    @Override
    public Page <PrEquiposTrabajoApiDTO> findByFechaAltaPosterior(Date fecha, Integer page, Integer size) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            return this.equiposTrabajoApiRepository.findByFechaAltaPosterior(fecha, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Previo fecha de alta
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaAltaPrevia(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            return this.equiposTrabajoApiRepository.findByFechaAltaPrevia(fecha, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Posterior fecha de modi
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiPosterior(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            return this.equiposTrabajoApiRepository.findByFechaModiPosterior(fecha, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Previo fecha de mod
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaModiPrevia(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            return this.equiposTrabajoApiRepository.findByFechaModiPrevia(fecha, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fechas de fin
    //Por fecha de alta
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaFin(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            Calendar cal = Calendar.getInstance();
            cal.setTime(fecha);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();
            return this.equiposTrabajoApiRepository.findByFechaFin(fecha, fin, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Posterior fecha de modi
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaFinPosterior(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);


            return this.equiposTrabajoApiRepository.findByFechaFinPosterior(fecha, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Previo fecha de mod
    @Override
    public Page<PrEquiposTrabajoApiDTO> findByFechaFinPrevia(Date fecha, Integer page, Integer size) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        try{
            Pageable pageable = PageRequest.of(page, size);

            return this.equiposTrabajoApiRepository.findByFechaFinPrevia(fecha, pageable).map(prEquiposTrabajoApiMapper);
        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //------------------ESCRITURA--------------------------
    @Override
    public ResponseEntity<PrEquiposTrabajo> publicarEquipoTrabajo(PrEquiposTrabajo prEquiposTrabajo, Integer idCiaAlta) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            Date hoy = new Date();

            prEquiposTrabajo.setIdCiaUsuarioAlta(idCiaAlta);
            prEquiposTrabajo.setFechaAlta(hoy);
            prEquiposTrabajo.setFechaModi(null);
            prEquiposTrabajo.setIdCiaUsuarioModi(null);

            PrEquiposTrabajo equiposTrabajo = this.equiposTrabajoApiRepository.save(prEquiposTrabajo);

            return new ResponseEntity<>(equiposTrabajo, HttpStatus.OK);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    //Patch
    @Override
    public ResponseEntity<PrEquiposTrabajo> patch(Map<String, Object> updates, Integer id, Integer userModi) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            PrEquiposTrabajo oldEquipo = this.equiposTrabajoApiRepository.findById(id).orElseThrow();

            // Aplicar cambios en los campos permitidos
            for (String campo : CAMPOS_IGNORADOS) {
                updates.remove(campo);
            }
            objectMapper.updateValue(oldEquipo, updates);

            oldEquipo.setIdCiaUsuarioModi(userModi);
            oldEquipo.setFechaModi(new Date());


            PrEquiposTrabajo equipoModificado = this.equiposTrabajoApiRepository.save(oldEquipo);
            return new ResponseEntity<>(equipoModificado, HttpStatus.OK);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    //Actualización masiva
    @Override
    public Page<PrEquiposTrabajoApiDTO> updatePorIdYFecha(PrEquiposTrabajo equipoModificar, Integer id, Date fecha, Integer idModi) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date fechaModi = new Date();

            int filasModificadas = this.equiposTrabajoApiRepository.updateByIdAndFecha(idModi, fechaModi, id, fecha, equipoModificar);
            Pageable pagina = PageRequest.of(0,20);
            if(filasModificadas>0) return this.equiposTrabajoApiRepository.findByFechaAltaAndIdAlta(fecha,id, pagina).map(prEquiposTrabajoApiMapper);

            log.warn("No se encontró el e   uipo con id {} y fecha {}", id, fecha);
            throw new IntranetException("Equipo no encontrada con ID: " + id + " y fecha " + fecha);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }


}
