package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.entity.mantenimiento.CtContactos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.ContactosService;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

public class ContactoControllerTest{

    @InjectMocks
    private ContactoController contactoController;

    @Mock
    private ContactosService contactosService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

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
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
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
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.CREATED, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }

    @Test
    public void testGetAllContacto() {
        MockSecurityTest.mockSecurity();
        CtContactos ctContactos = new CtContactos();
        List<CtContactos> contactosList = Arrays.asList(ctContactos);
        ResponseEntity<List<CtContactos>> result = null;

        try {
            Mockito.when(contactosService.getAllContactos()).thenReturn(contactosList);
            result = contactoController.getAllContacto();
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void testGetContacto() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<CtContactos>> result = null;

        try {
            Integer id = Integer.valueOf(0);
            CtContactos ctContactos = new CtContactos();
            Mockito.when(contactosService.getContacto(Mockito.anyInt())).thenReturn(ctContactos);
            result = contactoController.getAllContacto();
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void testBajaContactos() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<Void> result = null;

        try {
            Mockito.when(contactosService.deleteContacto(Mockito.anyInt(),Mockito.anyInt())).thenReturn(Integer.valueOf(0));
            result = contactoController.bajaContactos(Integer.valueOf(0),Integer.valueOf(0));
        } catch (IntranetException e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
}