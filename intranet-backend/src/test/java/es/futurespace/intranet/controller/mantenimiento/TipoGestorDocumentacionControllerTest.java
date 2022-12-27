package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.proyectos.ClienteLimitedDTO;
import es.futurespace.intranet.entity.mantenimiento.CtTiposGestorDocumentacion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoGestorDocumentacionService;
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

public class TipoGestorDocumentacionControllerTest {

    @InjectMocks
    private TipoGestorDocumentacionController tipoGestorDocumentacionController;

    @Mock
    private TipoGestorDocumentacionService tipoGestorDocumentacionService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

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
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }
}