package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtCompromisos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.CompromisosService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class CompromisosControllerTest{

    @InjectMocks
    private CompromisosController compromisosController;

    @Mock
    private CompromisosService compromisosService;

    @Test
    public void testCreateCompromiso() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtCompromisos> result = null;

        try {
            CtCompromisos compromisos = new CtCompromisos();
            compromisos.setIdCompromiso(0);
            Mockito.when(compromisosService.createCompromiso(Mockito.any(),Mockito.anyString()))
                    .thenReturn(compromisos);

            result = compromisosController.createCompromiso(new CtCompromisos());
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertNotNull(result.getBody());
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());

    }

    @Test
    public void testGetCompromisos() {
        MockSecurityTest.mockSecurity();

        Pageable pageable = PageRequest.of(0, 1);
        ResponseEntity<Page<CtCompromisos>> response = null;
        List<CtCompromisos> ctCompromisosList = new ArrayList<>();
        ctCompromisosList.add(new CtCompromisos());
        Page<CtCompromisos> compromisosPage =
                new PageImpl<>(ctCompromisosList, pageable, ctCompromisosList.size());


        ResponseEntity<Page<CtCompromisos>> result1 = null;
        ResponseEntity<Page<CtCompromisos>> result2 = null;

        try {
            Mockito.when(compromisosService.getTodosLosCompromisos(Mockito.anyString(), Mockito.any(Pageable.class)))
                    .thenReturn(compromisosPage);
            Mockito.when(compromisosService.getCompromisosActivos(Mockito.anyString(), Mockito.any(Pageable.class)))
                    .thenReturn(compromisosPage);

           result1 = compromisosController.getCompromisos(true, StringUtils.EMPTY, pageable);
           result2 = compromisosController.getCompromisos(false, StringUtils.EMPTY, pageable);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertTrue(!result1.getBody().isEmpty());
        Assertions.assertTrue(!result2.getBody().isEmpty());
    }

    @Test
    public void testUpdateCompromiso() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtCompromisos> result = null;

        try {
            CtCompromisos compromisos = new CtCompromisos();
            compromisos.setIdCompromiso(0);

            Mockito.when(compromisosService.updateCompromiso(Mockito.any(), Mockito.anyString()))
                    .thenReturn(compromisos);

            result = compromisosController.updateCompromiso(compromisos);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetCompromisoProyecto() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtCompromisos> result = null;
        CtCompromisos compromisos = new CtCompromisos();

        try {
            compromisos.setIdCompromiso(0);
            Mockito.when(compromisosService.getCompromiso(Mockito.anyInt(),Mockito.anyString()))
                    .thenReturn(compromisos);

            result = compromisosController.getCompromisoProyecto(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaCompromiso() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<Void> result = null;
        CtCompromisos compromiso = new CtCompromisos();

        try {
            Mockito.when(compromisosService.bajaCompromiso(Mockito.anyInt(), Mockito.anyString()))
                    .thenReturn(compromiso);

            result = compromisosController.bajaCompromiso(0);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);

    }

    @Test
    public void testActivarCompromiso() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtCompromisos> result = null;

        try {
            CtCompromisos compromisos = new CtCompromisos();
            compromisos.setIdCompromiso(0);

            Mockito.when(compromisosService.activarCompromiso(Mockito.any(), Mockito.anyString()))
                    .thenReturn(compromisos);

            result = compromisosController.activarCompromiso(compromisos);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

}