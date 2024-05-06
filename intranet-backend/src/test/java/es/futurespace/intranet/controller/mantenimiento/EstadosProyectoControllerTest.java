package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtEstadosProyecto;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.EstadosProyectoServiceImpl;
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
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
public class EstadosProyectoControllerTest {

    @InjectMocks
    private EstadosProyectoController estadosProyectoController;

    @Mock
    private EstadosProyectoServiceImpl estadosProyectoService;

    /**
     * Mock CtEstadosProyecto
     * @return CtEstadosProyecto
     */
    private CtEstadosProyecto mockCtEstadosProyecto() {
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdCiaUsuarioAlta(0);

        return ctEstadosProyecto;
    }

    @Test
    public void testGetAllEstadosProyecto() {
        Pageable pageable = PageRequest.of(0, 1);
        Page<CtEstadosProyecto> result1 = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        List<CtEstadosProyecto> ctEstadosProyectoList = Arrays.asList(ctEstadosProyecto);
        Page<CtEstadosProyecto> ctEstadosProyectoPage =
                new PageImpl<>(ctEstadosProyectoList,pageable,ctEstadosProyectoList.size());

        try {
            Mockito.when(estadosProyectoService.getAllEstadosProyecto(Mockito.any(),Mockito.anyBoolean()))
                    .thenReturn(ctEstadosProyectoPage);

            result1 = estadosProyectoController.getAllEstadosProyecto(pageable,true);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertFalse(result1.isEmpty());
    }

    @Test
    public void testGetEstadosProyectoForActiveProjectsOrAllProjects() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtEstadosProyecto>> result1 = null;

        List<CtEstadosProyecto> ctEstadosProyectoList = new ArrayList<>();
        ctEstadosProyectoList.add(mockCtEstadosProyecto());

        try {
            Mockito.when(estadosProyectoService.getEstadosProyectoForActiveProjectsOrAllProjects(Mockito.anyBoolean()))
                    .thenReturn(ctEstadosProyectoList);

            result1 = estadosProyectoController.getEstadosProyectoForActiveProjectsOrAllProjects(false);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertFalse(Objects.requireNonNull(result1.getBody()).isEmpty());
    }

    @Test
    public void testCreateEstadosProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadoProyecto(0);
        try {
            Mockito.when(estadosProyectoService.createEstadosProyecto(Mockito.any()))
                    .thenReturn(ctEstadosProyecto);

            result = estadosProyectoController.createEstadosProyecto(ctEstadosProyecto);
        } catch (Exception e){
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateEstadoOferta() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();
        ctEstadosProyecto.setIdEstadoProyecto(0);
        try {
            Mockito.when(estadosProyectoService.updateEstadosProyecto(Mockito.any()))
                    .thenReturn(ctEstadosProyecto);

            result = estadosProyectoController.actualizarEstadoProyecto(ctEstadosProyecto);
        } catch (Exception e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testBajaEstadoProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;
        CtEstadosProyecto ctEstadosProyecto = new CtEstadosProyecto();

        try{
            Mockito.when(estadosProyectoService.bajaEstadosProyecto(Mockito.anyInt()))
                    .thenReturn(ctEstadosProyecto);

            result =  estadosProyectoController.darDeBajaEstadoProyecto(0);
        } catch (IntranetException e) {
            Assertions.fail();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);

    }
    @Test
    public void testActivarEstadosProyecto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtEstadosProyecto> result = null;

        try {
            CtEstadosProyecto estadosProyecto = new CtEstadosProyecto();
            estadosProyecto.setIdEstadoProyecto(0);

            Mockito.when(estadosProyectoService.activarEstadosProyecto(Mockito.any()))
                    .thenReturn(estadosProyecto);

            result = estadosProyectoController.activarEstadosProyecto(estadosProyecto);
        } catch (Exception e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }
}