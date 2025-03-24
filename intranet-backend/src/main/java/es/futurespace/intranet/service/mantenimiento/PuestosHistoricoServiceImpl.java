package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.repository.mantenimiento.PuestosHistoricoRepository;

import es.futurespace.intranet.repository.mantenimiento.PuestosRepository;


import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.sql.Date;

import java.util.Optional;

/**
 * Clase que implementa interfaz PuestosService para la gestión de operaciones relativas a Puestos
 */
@Service
@Log4j2
public class PuestosHistoricoServiceImpl implements PuestosHistoricoService {
    private final PuestosHistoricoRepository puestosHistoricoRepository;
    private final PuestosRepository puestosRepository;


    public PuestosHistoricoServiceImpl(PuestosHistoricoRepository puestosHistoricoRepository,PuestosRepository puestosRepository
                                       ) {
        this.puestosHistoricoRepository = puestosHistoricoRepository;
        this.puestosRepository=puestosRepository;

    }



    /**
     * Servicio para devolver el coste/hora de un puesto
     * @param idPuesto
     * @param proyectoFechaInicio
     * @return
     */
    public double obtenerCosteHora(Integer idPuesto, Date proyectoFechaInicio) {
        // Intentar obtener el costeHora desde el historial
        Double costeHora = puestosHistoricoRepository.findHistoricalPuestoByDate(idPuesto, (java.sql.Date) proyectoFechaInicio);

        // Si no se encuentra en el historial, buscar en la tabla principal con los ultimos datos
        if (costeHora == null) {
            Optional<CtPuestos> puesto = puestosRepository.findById(idPuesto);

            if (puesto.isPresent()) {
                costeHora = puesto.get().getCosteHora();
            }
        }

        return costeHora != null ? costeHora : 0.0;
    }
}
