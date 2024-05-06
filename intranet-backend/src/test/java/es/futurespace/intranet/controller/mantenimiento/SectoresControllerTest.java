package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.SectoresService;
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
public class SectoresControllerTest{

    @InjectMocks
    private SectoresController sectoresController;

    @Mock
    private SectoresService sectoresService;

    /**
     * Mock CtSectores
     * @return CtSectores
     */
    private CtSectores mockCtSectores() {
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(0);
        return ctSectores;
    }

    @Test
    public void testGetAllSectores() {
        MockSecurityTest.mockSecurity();
        List<CtSectores> result = null;

        List<CtSectores> ctSectoresList = new ArrayList<>();
        ctSectoresList.add(mockCtSectores());

        try {
            Mockito.when(sectoresService.getAllSectores(Mockito.anyString(), Mockito.anyBoolean()))
                    .thenReturn(ctSectoresList);

            result = sectoresController.getAllSectores(true);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertFalse(result.isEmpty());
    }

    @Test
    public void testGetSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtSectores> result = null;

        try {
            Integer idSector = 0;
            CtSectores ctSectores = new CtSectores();

            Mockito.when(sectoresService.getSector(Mockito.any(),Mockito.any()))
                    .thenReturn(ctSectores);

            result = sectoresController.getSector(idSector);
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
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
            Assertions.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtSectores> result = null;

        try {
            Mockito.when(sectoresService.updateSector(Mockito.any(),Mockito.any()))
                    .thenReturn(mockCtSectores());
            result = sectoresController.updateSector(mockCtSectores());
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }
    @Test
    public void testDeleteSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(0);

        try{
            Integer id = 0;

            Mockito.when(sectoresService.bajaSector(Mockito.any(),Mockito.any()))
                    .thenReturn(ctSectores);

            result = sectoresController.deleteSector(id);
        } catch (Exception e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void testActivarSector() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtSectores> result = null;

        try {
            CtSectores ctSectores = new CtSectores();
            ctSectores.setIdSector(0);

            Mockito.when(sectoresService.activarSector(Mockito.any(), Mockito.anyString()))
                    .thenReturn(ctSectores);

            result = sectoresController.activarSector(ctSectores);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}