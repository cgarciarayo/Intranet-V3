package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IaImputacionesHorasBecaService {

    Page<IaImputacionesHoras> all(Pageable pageable);

    List<IaImputacionesHoras> consultarFechas(LocalDate startDate, LocalDate endDate);

    void modificarImputacion(IaImputacionesHoras imputacionModificada);

    void modificarImputacionId(Integer idImputacion, IaImputacionesHoras imputacionModificada);

    IaImputacionesHoras obtenerPorId(Integer idImputacion);

    IaImputacionesHoras crearImputacion(IaImputacionesHoras nuevaImputacion);

    List<IaImputacionesHoras> consultarPorFechaModiMayorOIgual(LocalDate fechaModi);
}
