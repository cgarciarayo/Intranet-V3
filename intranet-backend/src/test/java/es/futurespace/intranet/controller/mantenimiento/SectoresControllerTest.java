package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.*;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.SectoresService;
import junit.framework.TestCase;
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

public class SectoresControllerTest{

    @InjectMocks
    private SectoresController sectoresController;
    @Mock
    private SectoresService sectoresService;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testGetAllSectores() {
        MockSecurityTest.mockSecurity();
        List<CtSectores> result1 = null;
        List<CtSectores> result2 = null;
        CtSectores ctSectores = new CtSectores();
        List<CtSectores> ctSectoresList = Arrays.asList(ctSectores);


        try {
            Mockito.when(sectoresService.getAllSectores(Mockito.any(),Mockito.any()))
                    .thenReturn(ctSectoresList);

            result1 = sectoresController.getAllSectores(true);
            result2 = sectoresController.getAllSectores(false);
        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertTrue(!result1.isEmpty());
        Assert.assertTrue(!result2.isEmpty());
    }
    @Test
    public void testGetSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtSectores> result = null;

        try {
            Integer idSector = Integer.valueOf(0);
            CtSectores ctSectores = new CtSectores();

            Mockito.when(sectoresService.getSector(Mockito.any(),Mockito.any()))
                    .thenReturn(ctSectores);

            result = sectoresController.getSector(idSector);
        } catch (IntranetException e){
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
    @Test
    public void testCreateSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtSectores> result = null;

        try {
            CtSectores sector = new CtSectores();
            sector.setIdSector(0);

            Mockito.when(sectoresService.createSector(Mockito.any(), Mockito.any()))
                    .thenReturn(sector);

            result = sectoresController.createSector(new CtSectores());
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateSector() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtSectores> result = null;
        CtSectores sectores = new CtSectores();

        try {
            sectores.setIdSector(0);
            Mockito.when(sectoresService.updateSector(Mockito.any(),Mockito.any()))
                    .thenReturn(sectores);
            result = sectoresController.updateSector(sectores);
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);

    }
    @Test
    public void testDeleteSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(0);

        try{
            Integer id = Integer.valueOf(0);

            Mockito.when(sectoresService.bajaSector(Mockito.any(),Mockito.any()))
                    .thenReturn(ctSectores);

            result = sectoresController.deleteSector(id);
        } catch (IntranetException e) {
            Assert.fail();
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}