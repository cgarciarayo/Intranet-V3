package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.dto.fichajes.AcFichajesErroneosCreateDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesErroneosUpdateDTO;
import es.futurespace.intranet.entity.fichajes.AcFichajesErroneos;
import es.futurespace.intranet.exception.IntranetException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.Optional;

public interface AcFichajesErroneosDataverseService {

    AcFichajesErroneos create(AcFichajesErroneosCreateDTO createDTO) throws IntranetException;
    Optional<AcFichajesErroneos> getById(Integer id);
    AcFichajesErroneos patch(Integer id, AcFichajesErroneosUpdateDTO updateDTO) throws IntranetException;
    Page<AcFichajesErroneos> getAll(Pageable pageable);
    Page<AcFichajesErroneos> findByIdUsuario(Integer idUsuario, Pageable pageable) throws IntranetException;
    Page<AcFichajesErroneos> findByTipoFichaje(Integer tipoFichajeId, Pageable pageable) throws IntranetException;
    Page<AcFichajesErroneos> findByTarjeta(String tarjeta, Pageable pageable) throws IntranetException;
    Page<AcFichajesErroneos> findByTipoProcedencia(Integer tipoProcedenciaId, Pageable pageable) throws IntranetException;
    Page<AcFichajesErroneos> findByHoraFichajeBetween(Date horaInicio, Date horaFin, Pageable pageable) throws IntranetException;
    Page<AcFichajesErroneos> findByHoraFichajeAfter(Date hora, Pageable pageable) throws IntranetException;
    Page<AcFichajesErroneos> findByHoraFichajeBefore(Date hora, Pageable pageable) throws IntranetException;
}