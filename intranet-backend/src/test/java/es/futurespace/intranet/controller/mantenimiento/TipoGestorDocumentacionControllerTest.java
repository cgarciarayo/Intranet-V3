package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoGestorDocumentacionService;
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
public class TipoGestorDocumentacionControllerTest {

    @InjectMocks
    private TipoGestorDocumentacionController tipoGestorDocumentacionController;

    @Mock
    private TipoGestorDocumentacionService tipoGestorDocumentacionService;

    @Test
    public void testGetAllTiposGestorDocumentacion() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtTiposGestorDocumentacion>> result = null;
        List<CtTiposGestorDocumentacion> ctTiposGestorDocumentacionArrayList = new ArrayList<>();
        CtTiposGestorDocumentacion ctTiposGestorDocumentacion = new CtTiposGestorDocumentacion();
        ctTiposGestorDocumentacionArrayList.add(ctTiposGestorDocumentacion);
        try{
            Mockito.when(tipoGestorDocumentacionService.getAllTipoGestorDocumentacion())
                    .thenReturn(ctTiposGestorDocumentacionArrayList);
            result=tipoGestorDocumentacionController.getAllTiposGestorDocumentacion();
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertTrue(!result.getBody().isEmpty());

    }
}