package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosOferta;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.EstadosOfertaService;
import org.apache.commons.lang3.StringUtils;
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

import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class EstadosOfertaControllerTest {

    @InjectMocks
    private EstadosOfertaController estadosOfertaController;

    @Mock
    private EstadosOfertaService estadosOfertaService;

    @Test
    public void testCreateEstadoOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosOferta> result = null;
        CtEstadosOferta ctEstadosOferta = new CtEstadosOferta();
        ctEstadosOferta.setIdEstadoOferta(0);

        try{
            Mockito.when(estadosOfertaService.createEstadoOferta(Mockito.any()))
                    .thenReturn(ctEstadosOferta);

            result = estadosOfertaController.createEstadoOferta(ctEstadosOferta);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }

    @Test
    public void testGetAllEstadosOferta() {
        ResponseEntity<List<CtEstadosOferta>> result1 = null, result2 = null;
        CtEstadosOferta ctEstadosOferta = new CtEstadosOferta();
        List<CtEstadosOferta> ctEstadosOfertaList = Arrays.asList(ctEstadosOferta);

        try{
            Mockito.when(estadosOfertaService.getAllEstadosOferta())
                    .thenReturn(ctEstadosOfertaList);
            Mockito.when(estadosOfertaService.getAllEstadosOfertaActivas())
                    .thenReturn(ctEstadosOfertaList);

            result1 = estadosOfertaController.getAllEstadosOferta(true);
            result2 = estadosOfertaController.getAllEstadosOferta(false);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertTrue(!result1.getBody().isEmpty());

        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testUpdateEstadoOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosOferta> result = null;
        CtEstadosOferta ctEstadosOferta = new CtEstadosOferta();
        ctEstadosOferta.setIdEstadoOferta(0);

        try{
            Mockito.when(estadosOfertaService.updateEstadoOferta(Mockito.any()))
                    .thenReturn(ctEstadosOferta);

            result = estadosOfertaController.updateEstadoOferta(ctEstadosOferta);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadoOferta() {
        ResponseEntity<CtEstadosOferta> result = null;

        try{
            CtEstadosOferta ctEstadosOferta = new CtEstadosOferta();
            ctEstadosOferta.setIdEstadoOferta(0);

            Mockito.when(estadosOfertaService.getEstadoOfertaById(Mockito.any()))
                    .thenReturn(ctEstadosOferta);

            result = estadosOfertaController.getEstadoOferta(Integer.valueOf(0));
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetEstadoOfertaByName() {
        ResponseEntity<CtEstadosOferta> result = null;

        try{;
            CtEstadosOferta ctEstadosOferta = new CtEstadosOferta();
            ctEstadosOferta.setIdEstadoOferta(0);

            Mockito.when(estadosOfertaService.getEstadoOfertaByName(Mockito.anyString()))
                    .thenReturn(ctEstadosOferta);

            result = estadosOfertaController.getEstadoOfertaByName(StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaEstadoOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtEstadosOferta ctEstadosOferta = new CtEstadosOferta();

        try{
            Integer idEstadoOferta = Integer.valueOf(0);
            ctEstadosOferta.setIdEstadoOferta(idEstadoOferta);
            Mockito.when(estadosOfertaService.bajaEstadosOferta(Mockito.anyInt()))
                    .thenReturn(ctEstadosOferta);

            result = estadosOfertaController.bajaEstadoOferta(Integer.valueOf(0));
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }
    @Test
    public void testActivarEstadosOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosOferta> result = null;

        try {
            CtEstadosOferta estadosOferta = new CtEstadosOferta();
            estadosOferta.setIdEstadoOferta(0);

            Mockito.when(estadosOfertaService.activarEstadosOferta(Mockito.any()))
                    .thenReturn(estadosOferta);

            result = estadosOfertaController.activarEstadosOferta(estadosOferta);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}