import es.futurespace.intranet.controller.rrhh.InformeIngresosAnualesController;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.rss.IngresosAnualesServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InformeIngresosAnualesControllerTest {

    @InjectMocks
    private InformeIngresosAnualesController controller;

    @Mock
    private IngresosAnualesServiceImpl ingresosAnualesService;

    @Mock
    private HttpServletResponse response;

    @Test
    void testGetInformesEconomicos() throws Exception {

        // Mock de seguridad corporativo
        MockSecurityTest.mockSecurity("ROLE_ADMIN");

        ModelAndView mv = new ModelAndView();
        when(ingresosAnualesService.getInformeIngresoAnualExcel(response))
                .thenReturn(mv);

        ModelAndView result = controller.getInformesEconomicos(response);

        assertNotNull(result);
        assertEquals(mv, result);

        verify(ingresosAnualesService)
                .getInformeIngresoAnualExcel(response);

        SecurityContextHolder.clearContext();
    }

    @Test
    void testGetInformesEconomicos_RolNoAutorizado() {

        MockSecurityTest.mockSecurity("ROLE_USER");

        assertThrows(IntranetException.class, () -> {
            controller.getInformesEconomicos(response);
        });

        SecurityContextHolder.clearContext();
    }
}