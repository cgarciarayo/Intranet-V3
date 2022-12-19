package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.controller.comunicacion.ComunicacionController;
import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.comunicacion.ComunicacionService;
import lombok.SneakyThrows;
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

/**
 * Clase de test encargada de reproducir el comportamiento de ComunicacionController
 */
public class ComunicacionControllerTest {

    @InjectMocks
    private ComunicacionController comunicacionController;

    @Mock
    private ComunicacionService comunicacionService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getAllDocumentsTest() {
        MockSecurityTest.mockSecurity();

        List<CmDocumentos> cmDocumentosList = new ArrayList<>();
        cmDocumentosList.add(new CmDocumentos());
        Mockito.when(comunicacionService.getAllDocuments(Mockito.anyString(), Mockito.anyString())).
                thenReturn(cmDocumentosList);

        ResponseEntity<List<CmDocumentos>> result = null;
        try {
            result = comunicacionController.getAllDocuments(StringUtils.EMPTY);
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    public void newDocumentTest() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CmDocumentos> result = null;
        try {
            CmDocumentos documento = new CmDocumentos();
            documento.setIdDocumento(0);

            Mockito.when(comunicacionService.newDocument(Mockito.any(), Mockito.any(), Mockito.anyString())).
                    thenReturn(documento);

            result = comunicacionController.newDocument(new CmDocumentos());
        } catch (IntranetException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

}
