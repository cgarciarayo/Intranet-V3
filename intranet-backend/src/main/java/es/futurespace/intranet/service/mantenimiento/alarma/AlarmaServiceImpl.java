package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.cache.onstartup.AlarmasOnStartUpCache;
import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.ErroresEnum;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.AlarmasRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AlarmaServiceImpl implements AlarmaService {
    @Autowired
    private AlarmasRepository alarmasRepository;
    @Autowired
    private AlarmaPeriodicaManager alarmaPeriodicaManager;

    private static final Logger errorLog = FsLogManager.getErrorLog();
    private static final Logger log = FsLogManager.getLogger(AlarmaServiceImpl.class);
    private static final String STRING_DEFAULT_DEBUG = "[{}] {}";
    private static final String STRING_DEFAULT_ERROR = "[{}] {} : {}";
    private static final String STRING_DEFAULT_ERROR_LOG = "[{}] - {}";

    /**
     * Metodo que guarda una alarma en la base dde datos, y tras crearla, crea el hilo que la manejará
     *
     * @param userLoggedIn el usuario que crea la alarma
     * @param alarma       la alarma a crear
     * @return La alarma recien creada
     * @throws IntranetException Cuando los paramteros de la alarma a crear son nulos, o la fechaInicio anterior a la actual
     */
    @Override
    public AlAlarmas createAlarma(String userLoggedIn, AlAlarmas alarma) throws IntranetException {
        log.debug(STRING_DEFAULT_DEBUG, userLoggedIn, alarma);
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        alarma.setEstado(false);
        if (camposNoNulos(alarma)) {
            log.error("[{}] Alarma tiene campos nulos, lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ALARM_PARAMETERS);
        }
        // If the alarm is periodic and its init date is before the current, we dismiss it
        if (alarma.getTipoAlarma() && isFechaNotPosteriorALaActual(alarma.getFechaInicio())) {
            log.error("[{}] Alarma tiene la fechaInicio {} que es anterior a la actual, lanzando {}", userLoggedIn, alarma.getFechaInicio(),
                    IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ALARM_PARAMETERS);
        }
        AlAlarmas alarmaAux = alarmasOnStartUpCache.getAlarmaByNombre(alarma.getNombre());
        if (alarmaAux != null && alarmaAux.getFechaBaja() == null) {
            log.error("[{}] Alarma con nombre {} ya existe, lanzando {}", userLoggedIn, alarma.getNombre(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ALARM_ALREADY_EXISTS);
        }
        alarma.setEstado(true);
        alarma.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
        alarma.setFechaAlta(new java.sql.Date(System.currentTimeMillis()));
        AlAlarmas result = alarmasRepository.saveAndFlush(alarma);
        alarmasOnStartUpCache.reconfigure(); // We reset the cache with new data
        log.debug("[{}] alarma con id {} creada", userLoggedIn, alarma.getIdAlarma());

        if (alarma.getTipoAlarma()) //If the alarm is periodic we start it
            alarmaPeriodicaManager.arrancarHiloAlarma(alarma);
        return result;
    }

    @Override
    public List<AlAlarmas> getAllAlarmas(String userLoggedIn, boolean soloActivos) {
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        List<AlAlarmas> alarmasList;
        alarmasList = alarmasOnStartUpCache.getAllAlarmas(soloActivos);
        log.debug("[{}] Lista de todas las alarmas con tamano {}", userLoggedIn, alarmasList.size());
        return alarmasList;
    }

    @Override
    public List<AlAlarmas> getAllAlarmasEncendidas(String userLoggedIn) {
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        List<AlAlarmas> alarmasList;
        List<AlAlarmas> alarmasListEncendidas = new ArrayList<>();

        alarmasList = alarmasOnStartUpCache.getAllAlarmas(true);
        alarmasList.forEach(alarma -> {
            if (alarma.getEstado())
                alarmasListEncendidas.add(alarma);
        });
        log.debug("[{}] Lista de alarmas con size {}", userLoggedIn, alarmasListEncendidas.size());

        return alarmasListEncendidas;
    }

    @Override
    public List<AlAlarmas> getAllEventosUpdatedProject(String userLoggedIn, boolean soloActivos) {
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        List<AlAlarmas> alarmasListEventos;
        List<AlAlarmas> alarmasListEventosUpdatedProject = new ArrayList<>();

        alarmasListEventos = alarmasOnStartUpCache.getAllAlarmasEvent(soloActivos);
        alarmasListEventos.forEach(alarma -> {
            if (alarma.getNombre().equals(TipoEvento.MODIF_PROYECTO.getNombre()))
                alarmasListEventosUpdatedProject.add(alarma);
        });
        log.debug("[{}] alarmasListEventosUpdatedProject size {}", userLoggedIn, alarmasListEventosUpdatedProject.size());
        return alarmasListEventosUpdatedProject;
    }

    @Override
    public List<AlAlarmas> getAllEventosModifiedIA(String userLoggedIn, boolean soloActivos) {
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        List<AlAlarmas> alarmasListEventos;
        List<AlAlarmas> alarmasListEventosModifiedIA = new ArrayList<>();
        alarmasListEventos = alarmasOnStartUpCache.getAllAlarmasEvent(soloActivos);
        alarmasListEventos.forEach(alarma -> {
            if (alarma.getNombre().equals(TipoEvento.IA_MODIFICADO.getNombre()))
                alarmasListEventosModifiedIA.add(alarma);
        });
        log.debug("[{}] alarmasListEventosModifiedIA size {}", userLoggedIn, alarmasListEventosModifiedIA.size());
        return alarmasListEventosModifiedIA;
    }

    @Override
    public AlAlarmas updateAlarma(String userLoggedIn, AlAlarmas alarma) throws IntranetException {
        log.debug(STRING_DEFAULT_DEBUG, userLoggedIn, alarma);
        if (camposNoNulos(alarma)) {
            log.error("[{}] Alarma tiene campos nulos, lanzando {}", userLoggedIn, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.INVALID_ALARM_PARAMETERS);
        }
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        AlAlarmas alarmaAux = alarmasOnStartUpCache.getAlarmaById(alarma.getIdAlarma());
        if (alarmaAux == null) {
            log.error("[{}] Alarma con id {} no existe, lanzando {}", userLoggedIn, alarma.getIdAlarma(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ALARM_NOT_FOUND_TO_UPDATE);
        }

        if (alarma.getTipoAlarma()) { //If the alarm is periodic
            // If the alarm has been updated, we check if the new time is less than the actual
            if ((alarma.getFechaInicio().getTime() != alarmaAux.getFechaInicio().getTime())
                    && isFechaNotPosteriorALaActual(alarma.getFechaInicio())) {
                log.error("[{}] Alarma tiene la fechaInicio (modificada) {} que es anterior a la actual, lanzando {}", userLoggedIn, alarma.getFechaInicio(),
                        IntranetException.class.getSimpleName());
                throw new IntranetException(ErroresEnum.INVALID_ALARM_DATE);
            }
            Set<Thread> listThread = Thread.getAllStackTraces().keySet();
            //We have to search for the thread and stop it
            log.info("[{}] Buscando hilos por la alarma {} ...", userLoggedIn, alarma.getIdAlarma());
            for (Thread thread : listThread) {
                if (thread.getName().equals(alarma.getIdAlarma().toString())) {
                    log.info("[{}] Interrumpiendo el hilo {} ...", userLoggedIn, alarma.getIdAlarma());
                    thread.stop();
                    alarma.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
                    alarmasRepository.updateAlarma(alarma.getNombre(),
                            alarma.getPeriodicidad(), alarma.getDescripcion(), alarma.getColumnasEmail(), alarma.getTipoNotificacion(),
                            alarma.getConsulta(), alarma.getAsunto(), alarma.getFechaInicio(), alarma.getPlantilla(), alarma.getTipoAlarma(), alarma.getEstado(),
                            alarma.getIdCiaUsuarioModi(), alarma.getIdAlarma());
                    alarmasOnStartUpCache.reconfigure(); // We reset the cache with new data
                    alarmaPeriodicaManager.arrancarHiloAlarma(alarma);
                    return alarma;
                }
            }
            // In case the thread of given
            log.error("[{}] Thread con nombre {} no existe, lanzando {}", userLoggedIn, alarma.getIdAlarma(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ALARM_THREAD_NOT_FOUND);
        }
        //If the alarm is event
        alarma.setIdCiaUsuarioModi(SecurityUtils.getCurrentUserUidCia());
        alarmasRepository.updateAlarma(alarma.getNombre(),
                alarma.getPeriodicidad(), alarma.getDescripcion(), alarma.getColumnasEmail(), alarma.getTipoNotificacion(),
                alarma.getConsulta(), alarma.getAsunto(), alarma.getFechaInicio(), alarma.getPlantilla(), alarma.getTipoAlarma(), alarma.getEstado(),
                alarma.getIdCiaUsuarioModi(), alarma.getIdAlarma());
        alarmasOnStartUpCache.reconfigure(); // We reset the cache with new data
        return alarma;
    }

    @Override
    public AlAlarmas getAlarma(String userLoggedIn, Integer idAlarma) throws IntranetException {
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        AlAlarmas result = alarmasOnStartUpCache.getAlarmaById(idAlarma);
        if (result == null) { // If the alarm doesnt exist we throw an exception
            log.error("[{}] Alarma con id {} no encontrada, lanzando {}", userLoggedIn, idAlarma, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ALARM_NOT_FOUND);
        }
        return result;
    }

    @Override
    public AlAlarmas deleteAlarma(String userLoggedIn, Integer idAlarma) throws IntranetException {
        AlarmasOnStartUpCache alarmasOnStartUpCache = AlarmasOnStartUpCache.getInstance();
        AlAlarmas alarma = alarmasOnStartUpCache.getAlarmaById(idAlarma);
        if (alarma == null) {
            log.error("[{}] Alarma con id {} no encontrada, Lanando {}", userLoggedIn, idAlarma, IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ALARM_NOT_FOUND_TO_DELETE);
        }
        //We set the date and idCiaBaja to put it into the database
        alarma.setIdCiaUsuarioBaja(SecurityUtils.getCurrentUserUidCia());
        alarma.setFechaBaja(new Date(System.currentTimeMillis()));
        alarma.setEstado(false);
        if (alarma.getTipoAlarma()) { //If the alarm is periodic
            Set<Thread> listThread = Thread.getAllStackTraces().keySet();
            //We have to search for the thread and stop it
            log.info("[{}] Buscando hilos por la alarma {} ...", userLoggedIn, alarma.getIdAlarma());
            for (Thread thread : listThread) {
                if (thread.getName().equals(alarma.getIdAlarma().toString())) {
                    log.info("[{}] Interrumpiendo el hilo {} ...", userLoggedIn, alarma.getIdAlarma());
                    thread.stop();
                    log.info("[{}] Eliminando alarma con id {}", userLoggedIn, idAlarma);
                    alarmasRepository.dischargeAlarma(alarma.getFechaBaja(),
                            alarma.getIdCiaUsuarioBaja(), alarma.getIdAlarma());
                    alarmasOnStartUpCache.reconfigure(); // We reset the cache with new data
                    return alarma;
                }
            }
            // In case the thread of given
            log.error("[{}] Thread con nombre {} no existe, lanzando {}", userLoggedIn, alarma.getIdAlarma(), IntranetException.class.getSimpleName());
            throw new IntranetException(ErroresEnum.ALARM_THREAD_NOT_FOUND);
        }
        //If the alarm is event
        log.info("[{}] Eliminando alarma con id {}", userLoggedIn, idAlarma);
        alarmasRepository.dischargeAlarma(alarma.getFechaBaja(),
                alarma.getIdCiaUsuarioBaja(), alarma.getIdAlarma());
        alarmasOnStartUpCache.reconfigure(); // We reset the cache with new data
        return alarma;
    }

    private boolean camposNoNulos(AlAlarmas alarma) {
        if (alarma.getTipoAlarma()) {
            return (
                    alarma.getNombre() == null
                            || alarma.getDescripcion() == null
                            || alarma.getPeriodicidad() == null
                            || alarma.getTipoNotificacion() == null
                            || alarma.getConsulta() == null
                            || alarma.getAsunto() == null
                            || alarma.getPlantilla() == null
                            || alarma.getEstado() == null
                            || alarma.getTipoAlarma() == null

                            //Campos vacíos
                            || alarma.getNombre().isEmpty()
                            || alarma.getDescripcion().isEmpty()
                            || alarma.getTipoNotificacion().isEmpty()
                            || alarma.getPeriodicidad().toString().isEmpty()
                            || alarma.getFechaInicio().toString().isEmpty()
                            || alarma.getConsulta().isEmpty()
                            || alarma.getColumnasEmail().toString().isEmpty()
                            || alarma.getAsunto().isEmpty()
            );
        } else {
            return (alarma.getNombre() == null
                    || alarma.getDescripcion() == null
                    || alarma.getAsunto() == null
                    || alarma.getPlantilla() == null
                    || alarma.getTipoAlarma() == null);
        }
    }

    private boolean isFechaNotPosteriorALaActual(Date fechaInicio) {
        Calendar fechaActual = Calendar.getInstance();
        fechaActual.set(Calendar.SECOND, 0); // We clear the seconds and milliseconds
        fechaActual.set(Calendar.MILLISECOND, 0);
        Calendar fechaRecibida = Calendar.getInstance();
        fechaRecibida.setTime(fechaInicio); // We get the calendar of the received date

        //If the compare returns more than 0, it means fechaRecibida is after fechaActual
        return fechaRecibida.compareTo(fechaActual) < 0;
    }
}
