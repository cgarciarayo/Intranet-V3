package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ContactosService;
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

import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class ContactoControllerTest{

    @InjectMocks
    private ContactoController contactoController;

    @Mock
    private ContactosService contactosService;

    @Test
    public void testCreateContacto() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtContactos> result = null;
        CtContactos contactos = new CtContactos();
        contactos.setIdContacto(0);

        try {
            Mockito.when(contactosService.createContacto(Mockito.any()))
                    .thenReturn(contactos);
            result = contactoController.createContacto(contactos);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testUpdateContacto() {
        MockSecurityTest.mockSecurity();

        ResponseEntity<CtContactos> result = null;
        CtContactos contactos = new CtContactos();
        contactos.setIdContacto(0);

        try {
            Mockito.when(contactosService.updateContacto(Mockito.any()))
                    .thenReturn(contactos);
            result = contactoController.updateContacto(contactos);
        } catch (IntranetException e) {
            Assertions.fail();
        }
        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

    @Test
    public void testGetContactos() {
        MockSecurityTest.mockSecurity();
        CtContactos ctContactos = new CtContactos();
        Pageable pageable = PageRequest.of(0, 1);
        List<CtContactos> contactosList = Arrays.asList(ctContactos);
        ResponseEntity<Page<CtContactos>> result = null;

        Page<CtContactos> contactosPage =
                new PageImpl<>(contactosList, pageable, contactosList.size());

        try {
            Mockito.when(contactosService.getContactos(Mockito.any(Pageable.class),
                    Mockito.anyString()))
                    .thenReturn(contactosPage);
            result = contactoController.getContactos(pageable,
                    StringUtils.EMPTY);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }

    @Test
    public void testGetContacto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<CtContactos> result = null;

        try {
            CtContactos ctContactos = new CtContactos();
            Mockito.when(contactosService.getContacto(Mockito.anyInt())).thenReturn(ctContactos);
            result = contactoController.getContacto(0);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());

    }

    @Test
    public void testBajaContactos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;

        try {
            Mockito.when(contactosService.deleteContacto(Mockito.anyInt(),Mockito.anyInt())).thenReturn(0);
            result = contactoController.bajaContactos(0, 0);
        } catch (IntranetException e){
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}