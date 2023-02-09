package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.AlarmasRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class AlarmaServiceImpl implements AlarmaService {
    private static final Logger log = LoggerFactory.getLogger(AlarmaServiceImpl.class);
    private final AuthenticationFacade principal;
    private final AlarmasRepository alarmasRepository;
    private final AlarmaPeriodicaManager alarmaPeriodicaManager;

    @Autowired
    public AlarmaServiceImpl(AlarmasRepository alarmasRepository, AlarmaPeriodicaManager alarmaPeriodicaManager,
                             AuthenticationFacade principal) {
        this.principal = principal;
        this.alarmasRepository = alarmasRepository;
        this.alarmaPeriodicaManager = alarmaPeriodicaManager;
    }

    /**
     * Método que guarda una alarma en la base dde datos, y tras crearla, crea el hilo que la manejará
     *
     * @param alarma la alarma a crear
     * @return La alarma recien creada
     * @throws IntranetException Cuando los paramteros de la alarma a crear son nulos, o la fechaInicio anterior a la actual
     */
    @Override
    public AlAlarmas createAlarma(AlAlarmas alarma) throws IntranetException {
        // comprobar si ya existe un objeto con el nombre dado
        if (alarmasRepository.existsByNombre(alarma.getNombre())) {
            throw new IntranetException(ErroresEnum.ALARM_ALREADY_EXISTS);
        }
        // guardamos el nuevo objeto asignando como autor el usuario autenticado
        alarma.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        return alarmasRepository.save(alarma);
    }

    @Override
    public List<AlAlarmas> getAllAlarmas(boolean soloActivos) {
        return soloActivos ? alarmasRepository.findAllActivas() : alarmasRepository.findAll();
    }

    @Override
    public AlAlarmas updateAlarma(AlAlarmas alarma) throws IntranetException {
        AlAlarmas oldAlarma = alarmasRepository.findById(alarma.getIdAlarma())
                .orElseThrow(() -> new IntranetException(ErroresEnum.ALARM_NOT_FOUND));
        // copiar las propiedades que no son nulas
        PropertyUtils.copyNonNullProperties(alarma, oldAlarma);
        // actualizar usuario que ha modificado la alarma
        oldAlarma.setIdCiaUsuarioModi(principal.getLoggedIdCia());

        // si la alarma es periódica,
        if (Boolean.FALSE.equals(oldAlarma.getTipoAlarma())) {
            return alarmasRepository.save(oldAlarma);
        }

        log.info(LogConstants.LOG_ALARMA_SEARCH_HILOS, principal.getLoggedUsername(), alarma.getIdAlarma());
        return Thread.getAllStackTraces().keySet()
                .stream()
                .filter(thread -> Objects.equals(thread.getName(), alarma.getIdAlarma().toString()))
                .peek(Thread::interrupt)
                .map(thread -> alarmasRepository.save(oldAlarma))
                .peek(thread -> alarmaPeriodicaManager.arrancarHiloAlarma(alarma))
                .findFirst()
                .orElseThrow(() -> new IntranetException(ErroresEnum.ALARM_THREAD_NOT_FOUND));
    }

    @Override
    public AlAlarmas getAlarma(Integer idAlarma) throws IntranetException {
        return alarmasRepository.findById(idAlarma)
                .orElseThrow(() -> new IntranetException(ErroresEnum.ALARM_NOT_FOUND));
    }

    @Override
    public AlAlarmas deleteAlarma(Integer idAlarma) throws IntranetException {
        AlAlarmas alarma = alarmasRepository.findById(idAlarma)
                .orElseThrow(() -> new IntranetException(ErroresEnum.ALARM_NOT_FOUND));
        // actualizar estado, fecha de baja y usuario que ha dado de baja la alarma
        alarma.setIdCiaUsuarioBaja(principal.getLoggedIdCia());
        alarma.setFechaBaja(new Date(System.currentTimeMillis()));
        alarma.setEstado(false);

        // si la alarma es periódica
        if (Boolean.FALSE.equals(alarma.getTipoAlarma())) {
            return alarmasRepository.save(alarma);
        }

        log.info(LogConstants.LOG_ALARMA_SEARCH_HILOS, principal.getLoggedUsername(), alarma.getIdAlarma());
        return Thread.getAllStackTraces().keySet()
                .stream()
                .filter(thread -> Objects.equals(thread.getName(), alarma.getIdAlarma().toString()))
                .peek(Thread::interrupt)
                .map(thread -> alarmasRepository.save(alarma))
                .findFirst()
                .orElseThrow(() -> new IntranetException(ErroresEnum.ALARM_NOT_FOUND));
    }
}
