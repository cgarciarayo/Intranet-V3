package es.futurespace.intranet.service.mantenimiento.alarma;

import es.futurespace.intranet.entity.mantenimiento.AlAlarmas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.AlarmasRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import es.futurespace.intranet.utils.PropertyUtils;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.enums.ErroresEnum;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

import static es.futurespace.intranet.utils.constants.LogConstants.LOG_ERROR_RESPONSE;

@Service
@Log4j2
public class AlarmaServiceImpl implements AlarmaService {
    private final AuthenticationFacade principal;
    private final AlarmasRepository alarmasRepository;
    private final AlarmaPeriodicaManager alarmaPeriodicaManager;

    // Terminos de SQL que pueden modificar de alguna manera las tablas
    // El termino ADD tiene espacios antes y despues para asegurar que es una palabra suelta, y no esta contenido en otra
    private String [] tiposNoPermitidos = new String[]{"INSERT","UPDATE","SET",
                                                       "DELETE","REPLACE","CREATE",
                                                       "ALTER"," ADD ","DROP","MODIFY",
                                                       "CHANGE","COMMIT"};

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

        /**********************************************************************************************
         * Modificación: no se permitirá el guardado de una consulta con los literales definidos en   *
         * línea 24 cómo "tiposNoPermitidos", por lo que se ha optado por comprobar si el campo       *
         * consulta contiene alguno de estos. De ser así, saltará una excepción, en caso contrario    *
         * se guardará la alarma con normalidad.                                                      *
         **********************************************************************************************/

        boolean error = false;
        String consul = alarma.getConsulta();

        if (consul!=null) {
            for (String noPermitido : tiposNoPermitidos) {
                if (consul.toUpperCase().contains(noPermitido)) //Se comprueba en mayúsculas.
                {
                    error = true;
                    alarma = null;
                    throw new IntranetException(ErroresEnum.ALARM_INSERT_UPDATE_ERROR);
                }
            }
        }

        if(error == false)
        {
            // comprobar si ya existe un objeto con el nombre dado
            if (alarmasRepository.existsByNombre(alarma.getNombre())) {
                throw new IntranetException(ErroresEnum.ALARM_ALREADY_EXISTS);
            }
            // guardamos el nuevo objeto asignando como autor el usuario autenticado
            alarma.setIdCiaUsuarioAlta(principal.getLoggedIdCia());
        }
        return alarmasRepository.save(alarma);
    }

    @Override
    public List<AlAlarmas> getAllAlarmas(boolean soloActivos) {
        return soloActivos ? alarmasRepository.findAllActivas() : alarmasRepository.findAll();
    }

    @Override
    public AlAlarmas updateAlarma(AlAlarmas alarma) throws IntranetException {

        /**********************************************************************************************
         * Modificación: no se permitirá la edición de una consulta con los literales definidos en    *
         * línea 24 cómo "tiposNoPermitidos", por lo que se ha optado por comprobar si el campo       *
         * consulta contiene alguno de estos. De ser así, saltará una excepción, en caso contrario    *
         * se editará la alarma con normalidad.                                                       *
         **********************************************************************************************/

        AlAlarmas oldAlarma = null;
        boolean error = false;
        String consul = alarma.getConsulta();

        if (consul!=null) {
            for (String noPermitido : tiposNoPermitidos) {
                if (consul.toUpperCase().contains(noPermitido)) {
                    error = true;
                    oldAlarma = null;
                    log.info(noPermitido);
                    throw new IntranetException(ErroresEnum.ALARM_INSERT_UPDATE_ERROR);
                }
            }
        }

        if(error == false)
        {
            oldAlarma = alarmasRepository.findById(alarma.getIdAlarma())
                    .orElseThrow(() -> new IntranetException(ErroresEnum.ALARM_NOT_FOUND));
            // copiar las propiedades que no son nulas
            PropertyUtils.copyNonNullProperties(alarma, oldAlarma);
            // actualizar usuario que ha modificado la alarma
            oldAlarma.setIdCiaUsuarioModi(principal.getLoggedIdCia());
        }
        // y devolvemos la alarma actualizada
        return modificarAlarma(oldAlarma);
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
        // modificamos la alarma
        return modificarAlarma(alarma);
    }

    /**
     * Modifica una alarma parando el hilo ejecutado si existe y esta está activa para realizar una actualización
     * del objeto de manera segura, rearrancando el hilo una vez se ha actualizado el objeto en BBDD.
     *
     * @param alarma Alarma con los datos actualizados lista para guardar en BBDD
     * @return Alarma devuelta por BBDD tras la actualización
     */
    private AlAlarmas modificarAlarma(AlAlarmas alarma) {
        // si la alarma está activa y no es periódica
        if (Boolean.TRUE.equals(alarma.getEstado()) && Boolean.TRUE.equals(alarma.getTipoAlarma())) {
            // buscamos el hilo para interrumpirlo
            Thread.getAllStackTraces().keySet()
                    .stream()
                    .filter(thread -> Objects.equals(thread.getName(), alarma.getIdAlarma().toString()))
                    .findFirst()
                    .ifPresent(Thread::interrupt);
        }
        // guardamos la alarma
        AlAlarmas alarmaActualizada = alarmasRepository.save(alarma);
        // y rearrancamos el hilo si aplica
        if (Boolean.TRUE.equals(alarma.getEstado()) && Boolean.TRUE.equals(alarma.getTipoAlarma())) {
            alarmaPeriodicaManager.arrancarHiloAlarma(alarmaActualizada);
        }
        // y devolvemos la alarma actualizada
        return alarmaActualizada;
    }

    @Override
    public AlAlarmas activarAlarma(AlAlarmas alAlarmas, String userLoggedIn) throws IntranetException {
        try {
            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, alAlarmas);

            Integer idAlarma = alAlarmas.getIdAlarma();
            String nombre = alAlarmas.getNombre();

            AlAlarmas oldAlAlarmas = alarmasRepository.findById(idAlarma).get();

            log.debug(LogConstants.LOG_DEBUG_IN, userLoggedIn, alAlarmas);
            if(idAlarma == null || nombre == null){
                throw new IntranetException(ErroresEnum.INVALID_ALARM_ID);
            }

            log.debug(LogConstants.LOG_ALARMA_ACTIVE, userLoggedIn, idAlarma);


            //actualizamos fecha de baja y el usuario que la está realizando
            oldAlAlarmas.setFechaBaja(null);
            oldAlAlarmas.setIdCiaUsuarioBaja(null);
            oldAlAlarmas.setIdCiaUsuarioAlta(SecurityUtils.getCurrentUserUidCia());
            oldAlAlarmas = alarmasRepository.save(oldAlAlarmas);

            return oldAlAlarmas;

        } catch (Exception e) {
            log.error(LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
