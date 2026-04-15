package es.futurespace.intranet.service.rss;

import es.futurespace.intranet.excel.InformeIngresosAnualesProyectosExcelView;
import es.futurespace.intranet.projection.ReporteProyectoProjection;
import es.futurespace.intranet.repository.proyectos.ProyectoRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IngresosAnualesServiceTest {

    @InjectMocks
    private IngresosAnualesServiceImpl service;

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private InformeIngresosAnualesProyectosExcelView excelView;

    @Mock
    private HttpServletResponse response;

    private List<ReporteProyectoProjection> mockReporte;

    @BeforeEach
    void setUp() {
        ReporteProyectoProjection projection = mock(ReporteProyectoProjection.class);
        mockReporte = List.of(projection);
    }

    @Test
    void shouldReturnModelAndViewWithReporte() throws Exception {

        when(proyectoRepository.obtenerReporteProyectos())
                .thenReturn(mockReporte);

        ModelAndView result = service.getInformeIngresoAnualExcel(response);

        assertNotNull(result);
        assertEquals(excelView, result.getView());

        assertTrue(result.getModel().containsKey("reporte"));
        assertEquals(mockReporte, result.getModel().get("reporte"));

        verify(proyectoRepository).obtenerReporteProyectos();
        verifyNoMoreInteractions(proyectoRepository);
    }
}