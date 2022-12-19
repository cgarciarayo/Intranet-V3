package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CompaniaService;
import es.futurespace.intranet.service.mantenimiento.UbicacionesService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

public class UbicacionesControllerTest {
    @InjectMocks
    private UbicacionesController ubicacionesController;

    @Mock
    private UbicacionesService ubicacionesService;

    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetUbicaciones() {
        MockSecurityTest.mockSecurity();
        UbicacionesDTO ubicaciones = new UbicacionesDTO();
        ResponseEntity<UbicacionesDTO> result  = null;

        try {
            Mockito.when(ubicacionesService.getUbicaciones())
                    .thenReturn(ubicaciones);
            result = ubicacionesController.getUbicaciones();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody()!= null);


    }

    @Test
    public void testGetPaises() {
        MockSecurityTest.mockSecurity();
        CtPaises pais = new CtPaises();
        List<CtPaises> paisesList = Arrays.asList(pais);
        ResponseEntity<List<CtPaises>> result  = null;

        try {
            Mockito.when(ubicacionesService.getPaises())
                    .thenReturn(paisesList);
            result = ubicacionesController.getPaises();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody()!= null);

    }

    @Test
    public void testGetProvincias() {
        MockSecurityTest.mockSecurity();
        CtProvincias provincia = new CtProvincias();
        List<CtProvincias> provinciasList = Arrays.asList(provincia);
        ResponseEntity<List<CtProvincias>> result  = null;

        try {
            Mockito.when(ubicacionesService.getProvincias())
                    .thenReturn(provinciasList);
            result = ubicacionesController.getProvincias();
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody()!= null);
    }
}