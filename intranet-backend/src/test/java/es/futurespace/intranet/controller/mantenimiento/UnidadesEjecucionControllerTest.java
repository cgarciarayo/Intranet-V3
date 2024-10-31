package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.entity.mantenimiento.CtUnidadesEjecucion;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.UnidadesEjecucionService;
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
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
public class UnidadesEjecucionControllerTest {

    @InjectMocks
    private UnidadesEjecucionController unidadesEjecucionController;

    @Mock
    private UnidadesEjecucionService unidadesEjecucionService;

    @Test
    public void testGetAll() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtUnidadesEjecucion>> result = null;

        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<CtUnidadesEjecucion> unidadesEjecucionList = Collections.singletonList(unidadesEjecucion);

        try {
            Mockito.when(unidadesEjecucionService.getAllUnits())
                    .thenReturn(unidadesEjecucionList);
            result = unidadesEjecucionController.getAll();
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testGetUnidadesEjecucion(){
        MockSecurityTest.mockSecurity();

        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList = new ArrayList<>();
        Pageable pageable = PageRequest.of(0, 1);
        ResponseEntity<Page<UnidadesEjecucionDTO>> response = null;
        Page<UnidadesEjecucionDTO> unidadesEjecucionDTOPage =
                new PageImpl<>(unidadesEjecucionDTOList, pageable, 0);

        Mockito.when(unidadesEjecucionService.getUnidadesEjecicion(
                Mockito.anyBoolean(),
                Mockito.any(Pageable.class),
                Mockito.anyString()
        )).thenReturn(unidadesEjecucionDTOPage);

        try {
            response = unidadesEjecucionController.getUnidadesEjecucion(
                    pageable,
                    true,
                    StringUtils.EMPTY
            );
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        Assertions.assertNotNull(Objects.requireNonNull(response.getBody()).getContent());



    }

    @Test
    public void testUpdateUnidadEjecucion() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtUnidadesEjecucion> result = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        unidadesEjecucion.setIdUnidadEjecucion(0);
        unidadesEjecucion.setNombre("prueba");

        try {
            Mockito.when(unidadesEjecucionService.updateUnidadEjecucion(Mockito.any()))
                    .thenReturn(unidadesEjecucion);
            result = unidadesEjecucionController.updateUnidadEjecucion(unidadesEjecucion);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);
    }

    @Test
    public void testSearchUnidadesActivas() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<UnidadesEjecucionDTO>> result1 = null;
        ResponseEntity<List<UnidadesEjecucionDTO>> result2 = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        List<UnidadesEjecucionDTO> unidadesEjecucionDTOList = new ArrayList<>();

        unidadesEjecucion.setIdUnidadEjecucion(0);
        unidadesEjecucion.setNombre("prueba");
        List<CtUnidadesEjecucion> ctUnidadesEjecucionList = Collections.singletonList(unidadesEjecucion);

        try {
            Mockito.when(unidadesEjecucionService.getUnidadesEjecucionActivasList())
                    .thenReturn(ctUnidadesEjecucionList);
            Mockito.when(unidadesEjecucionService.setEmpleados(Mockito.any()))
                    .thenReturn(unidadesEjecucionDTOList);

            result1 = unidadesEjecucionController.searchUnidadesActivas(true);
            result2 = unidadesEjecucionController.searchUnidadesActivas(true);

        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result1.getStatusCode());
        Assertions.assertNotNull(result1);

        Assertions.assertEquals(HttpStatus.OK, result2.getStatusCode());
        Assertions.assertNotNull(result2);
    }

    @Test
    public void testDeleteUnidadEjecucion() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<Void> result = null;
        CtUnidadesEjecucion unidadesEjecucion = new CtUnidadesEjecucion();
        unidadesEjecucion.setIdUnidadEjecucion(0);

        try {
            Mockito.when(unidadesEjecucionService.deleteUnidadEjecucion(Mockito.any()))
                    .thenReturn(unidadesEjecucion);
            result = unidadesEjecucionController.deleteUnidadEjecucion(0);
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result);

    }

}