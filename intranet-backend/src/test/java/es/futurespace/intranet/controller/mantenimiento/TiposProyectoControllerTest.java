package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TiposProyectoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class TiposProyectoControllerTest {

    @InjectMocks
    private TiposProyectoController tiposProyectoController;

    @Mock
    private TiposProyectoService tiposProyectoService;

    /**
     * Mock CtTiposProyecto
     *
     * @return CtTiposProyecto
     */
    private CtTiposProyecto mockCtTiposProyecto() {
        CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();
        ctTiposProyecto.setIdTipoProyecto(0);
        return ctTiposProyecto;
    }

    @Test
    public void testCreateTipoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result = null;
        try {
            CtTiposProyecto proyectos = new CtTiposProyecto();
            proyectos.setIdTipoProyecto(0);
            Mockito.when(tiposProyectoService.createTipoProyectos(Mockito.any()))
                    .thenReturn(proyectos);

            result = tiposProyectoController.createTipoProyecto(new CtTiposProyecto());
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testGetAllTiposProyecto() {
        List<CtTiposProyecto> result;
        List<CtTiposProyecto> ctTiposProyectoList = new ArrayList<>();
        ctTiposProyectoList.add(mockCtTiposProyecto());

        Mockito.when(tiposProyectoService.getAllTipoProyectos(Mockito.anyBoolean()))
                .thenReturn(ctTiposProyectoList);

        result = tiposProyectoController.getAllTiposProyecto(true).getBody();
        Assertions.assertTrue(!result.isEmpty());
    }

    @Test
    public void testUpdateTipoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result = null;

        try {
            Mockito.when(tiposProyectoService.updateTipoProyectos(Mockito.any()))
                    .thenReturn(mockCtTiposProyecto());
            result = tiposProyectoController.updateTipoProyecto(mockCtTiposProyecto());
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetTipoProyecto() {
        ResponseEntity<CtTiposProyecto> result = null;

        try {
            Integer idTipoProyecto = Integer.valueOf(0);
            CtTiposProyecto ctTiposProyecto = new CtTiposProyecto();

            Mockito.when(tiposProyectoService.getTipoProyectos(Mockito.any()))
                    .thenReturn(ctTiposProyecto);

            result = tiposProyectoController.getTipoProyecto(idTipoProyecto);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaTiposProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtTiposProyecto> result = null;
        CtTiposProyecto proyectos = new CtTiposProyecto();

        try {
            Mockito.when(tiposProyectoService.bajaTipoProyectos(Mockito.anyInt()))
                    .thenReturn(proyectos);

            result = tiposProyectoController.bajaTiposProyecto(0);
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }
}