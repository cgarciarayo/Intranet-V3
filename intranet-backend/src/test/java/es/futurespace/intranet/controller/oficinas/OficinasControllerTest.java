package es.futurespace.intranet.controller.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.oficinas.OficinasService;
import org.apache.commons.lang3.StringUtils;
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

public class OficinasControllerTest{

    @InjectMocks
    OficinasController oficinasController;
    @Mock
    OficinasService oficinasService;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetAllOffices() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<List<CtOficinas>> response = null;
        List<CtOficinas> oficinas = new ArrayList<>();

        Mockito.when(oficinasService.getAllOffices(Mockito.anyString()))
                .thenReturn(oficinas);
        try {
            response = oficinasController.getAllOffices(StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

}