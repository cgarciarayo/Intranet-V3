package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.entity.mantenimiento.ClClientes;
import es.futurespace.intranet.entity.rentabilidad.RtEjecucionesRent;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRentApiRepository;
import es.futurespace.intranet.utils.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Transactional
@Log4j2
public class EjecucionesRentApiServiceImpl implements EjecucionesRentApiService{

    private final EjecucionesRentApiRepository repository;

    public EjecucionesRentApiServiceImpl(EjecucionesRentApiRepository repository) {
        this.repository = repository;
    }

    //Lectura de datos
    @Override
    public List<RtEjecucionesRent> getAllEjecuciones() {
        return this.repository.findAll();
    }

    @Override
    public Page<RtEjecucionesRent> getAllEjecucionesPageable(Pageable pageable){
        return this.repository.findAll(pageable);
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
    public List<RtEjecucionesRent> getEjecucionByIdProyecto(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdProyecto(id);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id de tipo de rentabilidad
    @Override
    public List<RtEjecucionesRent> getEjecucionByIdRentabilidad(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdTipoCalculoRentabilidad(id);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public List<RtEjecucionesRent> getEjecucionByIdCiaAlta(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdCiaUsuarioAlta(id);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public List<RtEjecucionesRent> getEjecucionByIdCiaModi(Integer id) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {

            return this.repository.findByIdCiaUsuarioModi(id);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por id cia usuario alta
    @Override
    public List<RtEjecucionesRent> getEjecucionByFechaAlta(Integer anio, Integer mes, Integer dia) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date inicio = new Date(anio,mes,dia);

            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();

            return this.repository.findByFechaAltaAnioMesDia(inicio, fin);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta posterior a la introducida
    @Override
    public List<RtEjecucionesRent> getEjecucionByFechaAltaPosterior(Integer anio, Integer mes, Integer dia) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date fecha = new Date(anio,mes,dia);


            return this.repository.findByFechaAltaPosterior(fecha);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha alta previa a la introducida
    @Override
    public List<RtEjecucionesRent> getEjecucionByFechaAltaPrevia(Integer anio, Integer mes, Integer dia) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date fecha = new Date(anio,mes,dia);


            return this.repository.findByFechaAltaPrevia(fecha);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion
    @Override
    public List<RtEjecucionesRent> getEjecucionByFechaModi(Integer anio, Integer mes, Integer dia) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date inicio = new Date(anio,mes,dia);

            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DATE, 1);

            Date fin = cal.getTime();

            return this.repository.findByFechaModiAnioMesDia(inicio, fin);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion posterior a la introducida
    @Override
    public List<RtEjecucionesRent> getEjecucionByFechaModiPosterior(Integer anio, Integer mes, Integer dia) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date fecha = new Date(anio,mes,dia);


            return this.repository.findByFechaModiPosterior(fecha);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }

    //Por fecha modificacion previa a la introducida
    @Override
    public List<RtEjecucionesRent> getEjecucionByFechaModiPrevia(Integer anio, Integer mes, Integer dia) throws IntranetException{
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();

        try {
            Date fecha = new Date(anio,mes,dia);


            return this.repository.findByFechaModiPrevia(fecha);

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
