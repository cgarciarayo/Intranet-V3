package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CompaniaService;
import es.futurespace.intranet.service.mantenimiento.ValoresService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

public class ValoresControllerTest{
    @InjectMocks
    private ValoresController valoresController;

    @Mock
    private ValoresService valoresService;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCreateValores() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtValores> result = null;
        CtValores valor = new CtValores();
        valor.setIdValor(0);
        valor.setDescripcion("descripcion");
        try {
            Mockito.when(valoresService.createValores(Mockito.any(CtValores.class)))
                    .thenReturn(valor);
            Mockito.when(valoresService.findValoresByDescripcion(Mockito.anyString()))
                    .thenReturn(valor);

            result = valoresController.createValores(valor);
        } catch (Exception e) {
                Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testGetAllValores() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtValores>> result1 = null;
        ResponseEntity<List<CtValores>> result2 = null;

        List<CtValores> valoresListActive = new ArrayList<>();
        List<CtValores> valoresList = new ArrayList<>();

        try {
            Mockito.when(valoresService.getValoresFiltereActive()).thenReturn(valoresListActive);
            Mockito.when(valoresService.getAllValores()).thenReturn(valoresList);

            result1 = valoresController.getAllValores(true);
            result2 = valoresController.getAllValores(false);
        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assert.assertTrue(result1.getBody() != null);
        Assert.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assert.assertTrue(result2.getBody() != null);
    }

    @Test
    public void testDeleteValores() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtValores> result = null;
        CtValores valores = new CtValores();
        valores.setIdValor(0);

        try {
            Mockito.when(valoresService.findValoresByIdValores(Mockito.any()))
                    .thenReturn(valores);
            Mockito.when(valoresService.bajaValores(Mockito.any())).thenReturn(valores);
            result = valoresController.deleteValores(0);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);

    }

    @Test
    public void testUpdateValores() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtValores> result = null;
        CtValores valores = new CtValores();
        valores.setIdValor(0);

        try {
            Mockito.when(valoresService.updateValores(Mockito.any(CtValores.class))).thenReturn(valores);
            Mockito.when(valoresService.findValoresByIdValores(Mockito.any())).thenReturn(valores);
            result = valoresController.updateValores(valores);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testGetValores() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtValores> result = null;
        CtValores valores = new CtValores();
        valores.setIdValor(0);

        try {
            Mockito.when(valoresService.findValoresByIdValores(Mockito.any())).thenReturn(valores);
            result = valoresController.getValores(0);
        } catch (Exception e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

}