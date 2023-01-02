package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtTiposDesarrollo;
import es.futurespace.intranet.entity.mantenimiento.CtTiposProyecto;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.TipoDesarrolloService;
import es.futurespace.intranet.service.mantenimiento.TiposActividadService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

public class TipoDesarrolloControllerTest extends TestCase {

    @InjectMocks
    private TipoDesarrolloController tipoDesarrolloController;

    @Mock
    private TipoDesarrolloService tipoDesarrolloService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    private CtTiposDesarrollo mockTiposDesarrollo(){
        CtTiposDesarrollo ctTiposDesarrollo = new CtTiposDesarrollo();
        ctTiposDesarrollo.setIdTipoDesarrollo(0);
        return ctTiposDesarrollo;
    }

    @Test
    @Ignore
    public void testCreateTipoDesarrollo() {
    }


    @Test
    @Ignore
    public void testGetAllTiposDesarrollo() {

    }

    public void testUpdateTipoDesarrollo() {
    }

    public void testGetTipoDesarrollo() {
    }

    public void testDischargeTipoDesarrollo() {
    }
}