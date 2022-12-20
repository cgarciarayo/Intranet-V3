package es.futurespace.intranet.controller.rentabilidad;

import es.futurespace.intranet.controller.proyectos.ProyectosController;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.proyectos.GestionProyectosService;
import es.futurespace.intranet.service.proyectos.OfertasService;
import es.futurespace.intranet.service.proyectos.ProyectoService;
import junit.framework.TestCase;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class OfertasControllerTest{
    @InjectMocks
    private OfertasController ofertasController;

    @Mock
    private OfertasService ofertasService;


    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetOfertaOfId() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testGetIdsProyectosWithOfertas() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testGetOfertasByIdProyecto() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testSetBajaOferta() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testAltaOfertas() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testUpdateOferta() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testGetOfertaVacia() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testAltaOferta() {
        MockSecurityTest.mockSecurity();
    }

    @Test
    public void testDescargaOferta() {
        MockSecurityTest.mockSecurity();
    }
}