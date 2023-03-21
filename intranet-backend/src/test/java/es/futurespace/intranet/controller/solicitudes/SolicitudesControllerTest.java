package es.futurespace.intranet.controller.solicitudes;

import es.futurespace.intranet.entity.mantenimiento.EmDomiciliosEmpleado;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.solicitudes.SolicitudesService;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.mail.MessagingException;
import java.util.ArrayList;
import java.util.List;

public class SolicitudesControllerTest {

    @InjectMocks
    SolicitudesController solicitudesController;
    @Mock
    SolicitudesService solicitudesService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetSolicitudesSobreesfuerzoValidacion() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<EmDiasSobreesfuerzo>> response = null;
        List<EmDiasSobreesfuerzo> emDiasSobreesfuerzoList = new ArrayList<>();

        try {
            Mockito.when(solicitudesService.getSolicitudesSobreesfuerzoPendienteValidar())
                    .thenReturn(emDiasSobreesfuerzoList);
            response = solicitudesController.getSolicitudesSobreesfuerzoValidacion();

        } catch (IntranetException e) {
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testGetSolicitudesSobreesfuerzoConsulta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Page<EmDiasSobreesfuerzo>> response;
        Pageable page = PageRequest.of(0, 8);
        Page<EmDiasSobreesfuerzo> solicitudesSobreesfuerzoValidacion = new PageImpl<>(new ArrayList<>(), page, 8);
        String ogirinViewManager = "manager";
        String ogirinViewAdministracion = "administraciónRRHH";

        try {
            Mockito.when(solicitudesService.getAllSolicitudesSobreesfuerzoByManager(Mockito.any(Pageable.class),
                            Mockito.any()))
                    .thenReturn(solicitudesSobreesfuerzoValidacion);
            Mockito.when(solicitudesService.getAllSolicitudesSobreesfuerzoByAdmin(Mockito.any(Pageable.class),
                            Mockito.any()))
                    .thenReturn(solicitudesSobreesfuerzoValidacion);

            response = solicitudesController.getSolicitudesSobreesfuerzoConsulta(
                    ogirinViewManager, page, StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

            response = solicitudesController.getSolicitudesSobreesfuerzoConsulta(
                    ogirinViewAdministracion, page, StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }
    }

    @Test
    public void testSetSolicitudSobreesfuerzoValidacion() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<EmDomiciliosEmpleado> response;

        try {
            Mockito.doNothing().when(solicitudesService).validarSolicitudSobreesfuerzo(Mockito.any(),
                    Mockito.any());
            response = solicitudesController.setSolicitudSobreesfuerzoValidacion(new EmDiasSobreesfuerzo(),
                    StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        } catch (IntranetException e) {
            Assert.fail();
        }

    }

    @Test
    public void testSaveSobreesfuerzo() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Object> response = null;
        EmDiasSobreesfuerzo solicitudSobreesfuerzo = new EmDiasSobreesfuerzo();

        try {
            Mockito.doNothing().when(solicitudesService).saveSolicitudSobreesfuerzo(Mockito.any());
            response = solicitudesController.saveSobreesfuerzo(solicitudSobreesfuerzo);
        } catch (IntranetException | MessagingException e) {
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

    }
}