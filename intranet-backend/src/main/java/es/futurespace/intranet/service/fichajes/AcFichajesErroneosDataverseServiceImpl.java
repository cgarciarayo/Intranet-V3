package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesErroneosCreateDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesErroneosUpdateDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.entity.fichajes.AcTipoFichaje;
import es.futurespace.intranet.entity.fichajes.AcTipoProcedencia;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesErroneosDataverseRepository;
import es.futurespace.intranet.repository.fichajes.AcTipoFichajeRepository;
import es.futurespace.intranet.repository.fichajes.AcTipoProcedenciaRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.utils.enums.ErroresEnum;

import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;
import java.util.Calendar;

@Service
@Log4j2
public class AcFichajesErroneosDataverseServiceImpl implements AcFichajesErroneosDataverseService {

    private final AcFichajesErroneosDataverseRepository fichajesErroneosRepository;
    private final EmpleadosRepository empleadosRepository;
    private final AcTipoFichajeRepository tipoFichajeRepository;
    private final AcTipoProcedenciaRepository tipoProcedenciaRepository;

    public AcFichajesErroneosDataverseServiceImpl(AcFichajesErroneosDataverseRepository fichajesErroneosRepository,
                                         EmpleadosRepository empleadosRepository,
                                         AcTipoFichajeRepository tipoFichajeRepository,
                                         AcTipoProcedenciaRepository tipoProcedenciaRepository) {
        this.fichajesErroneosRepository = fichajesErroneosRepository;
        this.empleadosRepository = empleadosRepository;
        this.tipoFichajeRepository = tipoFichajeRepository;
        this.tipoProcedenciaRepository = tipoProcedenciaRepository;
    }

    private Date adjustDateToDayStart(Date utilDate) {
        if (utilDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(utilDate);
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
    private Date adjustDateToDayEnd(Date utilDate) {
        if (utilDate == null) return null;
        Calendar cal = Calendar.getInstance();
        cal.setTime(utilDate);
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59); cal.set(Calendar.SECOND, 59); cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }


    @Override
    @Transactional
    public AcFichajesErroneos create(AcFichajesErroneosCreateDTO createDTO) throws IntranetException {
        log.info("Creando nuevo AcFichajesErroneos para usuario ID: {}", createDTO.getIdUsuario());

        // 1. Validar existencia de IDs relacionados, para migración, se podrían omitir estas validaciones

        empleadosRepository.findByIdCiaEmpleado(createDTO.getIdUsuario()) // Asumiendo que idUsuario es un idCiaEmpleado
                .orElseThrow(() -> new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND));

        AcTipoFichaje tipoFichaje = tipoFichajeRepository.findById(createDTO.getTipoFichajeId())
                .orElseThrow(() -> new IntranetException("Tipo fichaje no encontrado")); //Habría que crear ErroresEnum.TIPO_FICHAJE_NOT_FOUND, ya que no lo he visto y creo que no existe

        AcTipoProcedencia tipoProcedencia = tipoProcedenciaRepository.findById(createDTO.getTipoProcedenciaId())
                .orElseThrow(() -> new IntranetException("Tipo procedencia no encontrado")); //Habría que crear ErroresEnum.TIPO_PROCEDENCIA_NOT_FOUND, ya que no lo he visto y creo que no existe


        // 2. Mapear DTO a Entidad
        AcFichajesErroneos nuevoFichaje = new AcFichajesErroneos();
        nuevoFichaje.setIdUsuario(createDTO.getIdUsuario());
        nuevoFichaje.setAcTipoFichaje(tipoFichaje);
        nuevoFichaje.setTarjeta(createDTO.getTarjeta());
        nuevoFichaje.setAcTipoProcedencia(tipoProcedencia);
        nuevoFichaje.setHoraFichaje(createDTO.getHoraFichaje());

        try {
            return fichajesErroneosRepository.save(nuevoFichaje);
        } catch (Exception e) {
            log.error("Error al guardar AcFichajesErroneos: {}", e.getMessage(), e);
            throw new IntranetException("Error al crear el fichaje erróneo.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AcFichajesErroneos> getById(Integer id) {
        log.info("Buscando AcFichajesErroneos con id: {}", id);
        return fichajesErroneosRepository.findById(id);
    }

    @Override
    @Transactional
    public AcFichajesErroneos patch(Integer id, AcFichajesErroneosUpdateDTO updateDTO) throws IntranetException {
        log.info("Actualizando parcialmente AcFichajesErroneos con id: {}", id);
        AcFichajesErroneos existingFichaje = fichajesErroneosRepository.findById(id)
                .orElseThrow(() -> new IntranetException("Fichaje Erróneo no encontrado con ID: " + id)); //Habría que crear ErroresEnum.FICHAJE_ERRONEO_NOT_FOUND, ya que no lo he visto y creo que no existe


        boolean modified = false;

        if (updateDTO.getIdUsuario() != null) {
            existingFichaje.setIdUsuario(updateDTO.getIdUsuario());
            modified = true;
        }
        if (updateDTO.getTipoFichajeId() != null) {
            AcTipoFichaje tipoFichaje = tipoFichajeRepository.findById(updateDTO.getTipoFichajeId())
                    .orElseThrow(() -> new IntranetException("Tipo de Fichaje con ID " + updateDTO.getTipoFichajeId() + " no encontrado para actualizar."));
            existingFichaje.setAcTipoFichaje(tipoFichaje);
            modified = true;
        }
        if (updateDTO.getTarjeta() != null) {
            existingFichaje.setTarjeta(updateDTO.getTarjeta());
            modified = true;
        }
        if (updateDTO.getTipoProcedenciaId() != null) {
            AcTipoProcedencia tipoProcedencia = tipoProcedenciaRepository.findById(updateDTO.getTipoProcedenciaId())
                    .orElseThrow(() -> new IntranetException("Tipo de Procedencia con ID " + updateDTO.getTipoProcedenciaId() + " no encontrado para actualizar."));
            existingFichaje.setAcTipoProcedencia(tipoProcedencia);
            modified = true;
        }
        if (updateDTO.getHoraFichaje() != null) {
            existingFichaje.setHoraFichaje(updateDTO.getHoraFichaje());
            modified = true;
        }
        if (modified) {
            try {
                return fichajesErroneosRepository.save(existingFichaje);
            } catch (Exception e) {
                log.error("Error al actualizar AcFichajesErroneos con id {}: {}", id, e.getMessage(), e);
                throw new IntranetException("Error al actualizar el fichaje erróneo.");
            }
        }
        return existingFichaje;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> getAll(Pageable pageable) {
        return fichajesErroneosRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByIdUsuario(Integer idUsuario, Pageable pageable) throws IntranetException {
        if (idUsuario == null) throw new IntranetException(ErroresEnum.ID_CIA_EMPLOYEE_NULL);
        if (empleadosRepository.findByIdCiaEmpleado(idUsuario).isEmpty()) {
            throw new IntranetException(ErroresEnum.EMPLOYEE_NOT_FOUND);
        }
        return fichajesErroneosRepository.findByIdUsuario(idUsuario, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByTipoFichaje(Integer tipoFichajeId, Pageable pageable) throws IntranetException {
        if (tipoFichajeId == null) throw new IntranetException("ID de Tipo de Fichaje es obligatorio.");
        if (tipoFichajeRepository.findById(tipoFichajeId).isEmpty()) {
            throw new IntranetException("Tipo de Fichaje con ID " + tipoFichajeId + " no encontrado.");
         }
        return fichajesErroneosRepository.findByAcTipoFichaje_TipoFichaje(tipoFichajeId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByTarjeta(String tarjeta, Pageable pageable) throws IntranetException {
        if (tarjeta == null || tarjeta.trim().isEmpty()) throw new IntranetException("El número de tarjeta es obligatorio.");
        return fichajesErroneosRepository.findByTarjeta(tarjeta, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByTipoProcedencia(Integer tipoProcedenciaId, Pageable pageable) throws IntranetException {
        if (tipoProcedenciaId == null) throw new IntranetException("ID de Tipo de Procedencia es obligatorio.");
        if (tipoProcedenciaRepository.findById(tipoProcedenciaId).isEmpty()) {
            throw new IntranetException("Tipo de Procedencia con ID " + tipoProcedenciaId + " no encontrado.");
        }
        return fichajesErroneosRepository.findByAcTipoProcedencia_IdProcedencia(tipoProcedenciaId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByHoraFichajeBetween(Date horaInicio, Date horaFin, Pageable pageable) throws IntranetException {
        if (horaInicio == null || horaFin == null) throw new IntranetException("Las fechas de inicio y fin son obligatorias.");
        if (horaInicio.after(horaFin)) throw new IntranetException("Fecha de inicio no puede ser posterior a fecha de fin.");
        //Date inicioDia = adjustDateToDayStart(horaInicio);
        //Date finDia = adjustDateToDayEnd(horaFin);
        return fichajesErroneosRepository.findByHoraFichajeBetween(horaInicio, horaFin, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByHoraFichajeAfter(Date hora, Pageable pageable) throws IntranetException {
        if (hora == null) throw new IntranetException("La fecha es obligatoria.");
        Date finDia = adjustDateToDayEnd(hora); // Después del final del día proporcionado
        return fichajesErroneosRepository.findByHoraFichajeAfter(finDia, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AcFichajesErroneos> findByHoraFichajeBefore(Date hora, Pageable pageable) throws IntranetException {
        if (hora == null) throw new IntranetException("La fecha es obligatoria.");
        Date inicioDia = adjustDateToDayStart(hora);
        return fichajesErroneosRepository.findByHoraFichajeBefore(inicioDia, pageable);
    }
}
