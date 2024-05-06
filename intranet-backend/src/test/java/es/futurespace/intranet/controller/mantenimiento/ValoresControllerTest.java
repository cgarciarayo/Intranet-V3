package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtValores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ValoresService;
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
public class ValoresControllerTest {
    @InjectMocks
    private ValoresController valoresController;

    @Mock
    private ValoresService valoresService;

    @Test
    public void testGetAllValores() {
        ResponseEntity<List<CtValores>> result1 = null;
        ResponseEntity<List<CtValores>> result2 = null;

        List<CtValores> valoresListActive = new ArrayList<>();
        List<CtValores> valoresList = new ArrayList<>();

        try {
            Mockito.when(valoresService.getValoresFilteredActive()).thenReturn(valoresListActive);
            Mockito.when(valoresService.getAllValores()).thenReturn(valoresList);

            result1 = valoresController.getAllValores(true);
            result2 = valoresController.getAllValores(false);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertNotNull(result1.getBody());

        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertNotNull(result2.getBody());
    }

    @Test
    public void testUpdateValores() {

        ResponseEntity<CtValores> result = null;
        CtValores valores = new CtValores();
        valores.setIdValor(0);

        try {
            Mockito.when(valoresService.updateValores(Mockito.any(CtValores.class))).thenReturn(valores);
            result = valoresController.updateValores(valores);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetValores() {

        ResponseEntity<CtValores> result = null;
        CtValores valores = new CtValores();
        valores.setIdValor(0);

        try {
            Mockito.when(valoresService.findValoresByIdValores(Mockito.any())).thenReturn(valores);
            result = valoresController.getValores(0);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

}