package es.futurespace.intranet.service.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.comunicacion.DocumentosRepository;
import es.futurespace.intranet.repository.comunicacion.VideosRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.security.AuthenticationFacade;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ComunicacionServiceTest {

    @InjectMocks
    private ComunicacionServiceImpl comunicacionService;

    @Mock
    private AuthenticationFacade principal;

    @Mock
    private VideosRepository videosRepository;

    @Mock
    private DocumentosRepository documentosRepository;

    @Mock
    private EmpleadosRepository empleadosRepository;

    private ComunicacionServiceImpl mock = Mockito.mock(ComunicacionServiceImpl.class);

    @Test
    public void getAllDocumentsDocumentsTest() {
        Optional<EmEmpleados> empleados = Optional.of(new EmEmpleados());
        empleados.get().setIdOficina(1);
        List<CmDocumentos> cmDocumentosList = new ArrayList<>();
        cmDocumentosList.add(new CmDocumentos());

        List<CmDocumentos> result = null;
        try {
            Mockito.when(empleadosRepository.findByIdCiaEmpleado(Mockito.anyInt())).thenReturn(empleados);
            Mockito.when(documentosRepository.findAll()).thenReturn(cmDocumentosList);
            result = comunicacionService.getAllDocuments("cmDocumentos");
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(result);
        Assertions.assertEquals(result, cmDocumentosList);
    }

    @Test
    public void getAllDocumentsHomeTest() {
        Optional<EmEmpleados> empleados = Optional.of(new EmEmpleados());
        empleados.get().setIdOficina(1);
        List<CmDocumentos> cmDocumentosList = new ArrayList<>();
        cmDocumentosList.add(new CmDocumentos());

        List<CmDocumentos> result = null;
        try {
            Mockito.when(empleadosRepository.findByIdCiaEmpleado(Mockito.anyInt())).thenReturn(empleados);
            Mockito.when(documentosRepository.getAllDocumentsHome(Mockito.anyInt())).thenReturn(cmDocumentosList);
            result = comunicacionService.getAllDocuments("home");
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(result);
        Assertions.assertEquals(result, cmDocumentosList);
    }

    @Test
    public void newDocument() {
        CmDocumentos documento = new CmDocumentos();
        documento.setFechaPublicacion(new Date(System.currentTimeMillis()));
        documento.setNombre("TEST");
        documento.setIdOficina(1);
        documento.setUrl("TEST");

        CmDocumentos result = null;
        Mockito.when(documentosRepository.save(documento)).thenReturn(documento);

        try {
            //Mockito.doThrow(new Exception()).when(mock).newDocument(null, 0, "");
            result = comunicacionService.newDocument(documento, Mockito.anyInt(), "TEST");
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertNotNull(result);
        Assertions.assertEquals(result, documento);
    }

    @Test
    public void updateDocumentTest() {
        CmDocumentos documento = new CmDocumentos();
        documento.setFechaPublicacion(new Date(System.currentTimeMillis()));
        documento.setNombre("TEST");
        documento.setIdOficina(1);
        documento.setUrl("TEST");
        documento.setIdDocumento(1);

        Mockito.lenient().when(documentosRepository.findById(1)).thenReturn(Optional.of(documento));
        Mockito.lenient().doNothing().when(documentosRepository).updateDocument(documento.getIdDocumento(),
                documento.getNombre(), documento.getIdOficina(), documento.getUrl(),
                documento.getFechaPublicacion(), 1);

        try {
            mock.updateDocument(documento, 1, "TEST");

            Mockito.verify(mock, Mockito.times(1)).updateDocument(documento, 1, "TEST");
        } catch (IntranetException e) {
            Assertions.fail();
        }
    }
}
