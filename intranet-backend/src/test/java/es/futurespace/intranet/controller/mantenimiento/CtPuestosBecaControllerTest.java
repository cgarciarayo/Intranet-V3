package es.futurespace.intranet.controller.mantenimiento;


import es.futurespace.intranet.entity.mantenimiento.CtPuestos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.mantenimiento.CtPuestosBecaService;
import es.futurespace.intranet.utils.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.sql.Date;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
public class CtPuestosBecaControllerTest {

    @InjectMocks
    private CtPuestosBecaController controller;

    @Mock
    private CtPuestosBecaService service;

    @BeforeEach
    public void mockSecurity() throws IntranetException {
        Mockito.mockStatic(SecurityUtils.class);
        Mockito.when(SecurityUtils.getCurrentUserUidCia()).thenReturn(1);
        Mockito.when(SecurityUtils.getCurrentUserLogin()).thenReturn("testUser");
    }

    @Test
    public void testGetById_ok() throws IntranetException {
        CtPuestos puesto = new CtPuestos();
        puesto.setIdPuesto(1);

        Mockito.when(service.findById(1)).thenReturn(Optional.of(puesto));
        ResponseEntity<CtPuestos> response = controller.getById(1, 1);

        assertEquals(OK, response.getStatusCode());
        assertEquals(puesto, response.getBody());
    }

    @Test
    public void testGetModifiedSince_ok() throws IntranetException {
        Date since = Date.valueOf("2024-01-01");
        List<CtPuestos> list = Arrays.asList(new CtPuestos());

        Mockito.when(service.findByFechaModiAfter(since)).thenReturn(list);
        ResponseEntity<List<CtPuestos>> response = controller.getModifiedSince(since, 1);

        assertEquals(OK, response.getStatusCode());
        assertEquals(list, response.getBody());
    }

    @Test
    public void testCreate_ok() throws IntranetException {
        CtPuestos newPuesto = new CtPuestos();
        CtPuestos saved = new CtPuestos();
        saved.setIdPuesto(1);

        Mockito.when(service.save(any(CtPuestos.class))).thenReturn(saved);
        ResponseEntity<CtPuestos> response = controller.create(newPuesto, 1);

        assertEquals(CREATED, response.getStatusCode());
        assertEquals(1, response.getBody().getIdPuesto());
    }

    @Test
    public void testPut_ok() throws IntranetException {
        CtPuestos updated = new CtPuestos();
        updated.setNombre("Updated");

        Mockito.when(service.update(any(), any())).thenReturn(Optional.of(updated));
        ResponseEntity<?> response = controller.update(1, updated, 1);

        assertEquals(OK, response.getStatusCode());
        assertEquals("Updated", ((CtPuestos) response.getBody()).getNombre());
    }

    @Test
    public void testPatch_ok() throws IntranetException {
        CtPuestos partial = new CtPuestos();
        partial.setCosteHora(99.9);

        Mockito.when(service.partialUpdate(any(), any())).thenReturn(Optional.of(partial));
        ResponseEntity<?> response = controller.partialUpdate(1, partial, 1);

        assertEquals(OK, response.getStatusCode());
        assertEquals(99.9, ((CtPuestos) response.getBody()).getCosteHora());
    }

    @Test
    public void testUnauthorizedAccess() {
        IntranetException thrown = assertThrows(IntranetException.class, () -> {
            controller.getById(1, 999);
        });
        assertEquals("Acceso no autorizado", thrown.getMessage());
    }
}
