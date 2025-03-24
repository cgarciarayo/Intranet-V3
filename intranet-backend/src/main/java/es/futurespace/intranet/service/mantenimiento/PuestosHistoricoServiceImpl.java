package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.rentabilidad.RtCostesHoraRent;
import es.futurespace.intranet.repository.mantenimiento.PuestosHistoricoRepository;

import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;


import es.futurespace.intranet.repository.rentabilidad.RtCostesHoraRentRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.sql.Date;

/**
 * Clase que implementa interfaz PuestosService para la gestión de operaciones relativas a Puestos
 */
@Service
@Log4j2
public class PuestosHistoricoServiceImpl implements PuestosHistoricoService {
    private final PuestosHistoricoRepository puestosHistoricoRepository;
    private final PuestosRepository puestosRepository;
    private final RtCostesHoraRentRepository rtCostesHoraRentRepository;


    public PuestosHistoricoServiceImpl(PuestosHistoricoRepository puestosHistoricoRepository,PuestosRepository puestosRepository,
                                       RtCostesHoraRentRepository rtCostesHoraRentRepository) {
        this.puestosHistoricoRepository = puestosHistoricoRepository;
        this.puestosRepository=puestosRepository;
        this.rtCostesHoraRentRepository = rtCostesHoraRentRepository;

    }



    /**
     * Servicio para devolver el coste/hora de un puesto
     * @param idPuesto
     * @param proyectoFechaInicio
     * @return
     */
    public double obtenerCosteHora(Integer idPuesto, Date proyectoFechaInicio) {

        /*********************************************************************************************
         * Modificación: se realizó una nueva consulta para la nueva tabla RT_COSTES_HORA_RENT, de   *
         * donde se van a leer ahora los costes/hora.                                                *
         *********************************************************************************************/

        RtCostesHoraRent rtCostesHoraRent = rtCostesHoraRentRepository.findCosteHoraPuesto(idPuesto, proyectoFechaInicio);
        if (rtCostesHoraRent == null || rtCostesHoraRent.getCosteHora() == null)
        {
            return 0.0;
        }

        return rtCostesHoraRent.getCosteHora();

        // Intentar obtener el costeHora desde el historial
        /*Double costeHora = puestosHistoricoRepository.findHistoricalPuestoByDate(idPuesto, (java.sql.Date) proyectoFechaInicio);

        // Si no se encuentra en el historial, buscar en la tabla principal con los ultimos datos
        if (costeHora == null) {
            Optional<CtPuestos> puesto = puestosRepository.findById(idPuesto);

            if (puesto.isPresent()) {
                costeHora = puesto.get().getCosteHora();
            }
        }

        return costeHora != null ? costeHora : 0.0;*/
    }
}