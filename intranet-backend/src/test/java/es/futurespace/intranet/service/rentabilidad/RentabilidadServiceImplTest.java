package es.futurespace.intranet.service.rentabilidad;

import es.futurespace.intranet.dto.rentabilidad.EjecucionesProyectoDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.rentabilidad.EjecucionesRepository;
import es.futurespace.intranet.repository.rentabilidad.RtEstadosRentabilidadRepository;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static javafx.beans.binding.Bindings.when;

public class RentabilidadServiceImplTest {

    @Mock
    private  EstadosRentabilidadService estadosRentabilidadService;
    @Mock
    private  EjecucionesService ejecucionesService;
    @Mock
    private  EjecucionesRepository ejecucionesRepository;
    @Mock
    private  RtEstadosRentabilidadRepository rtEstadosRentabilidadRepository;

    @InjectMocks
    private RentabilidadServiceImpl rentabilidadService;

    private EjecucionesProyectoDTO ejecucionesProyectoDTO;

    private Map<String, Double> mapCoste;

    @Test
    public void testSaveEjecucionesAndUpdateRentabilidad() throws IntranetException {
        MockitoAnnotations.initMocks(this);
        ejecucionesProyectoDTO = new EjecucionesProyectoDTO();
        mapCoste = new HashMap<>();
        mapCoste.put("Coste1", 300.0);
        ejecucionesProyectoDTO.setIdProyecto(1);
        ejecucionesProyectoDTO.setCosteTotal(mapCoste);

        when(ejecucionesService.saveEjecuciones(ejecucionesProyectoDTO)).thenReturn(null);
        when(estadosRentabilidadService.updateRentabilidadActualFinal(1)).thenReturn(null);
    }
}