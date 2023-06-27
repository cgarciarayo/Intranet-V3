package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.proyectos.PedidosProyectoService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PedidoControllerTest {

    @InjectMocks
    private PedidoController pedidoController;

    @Mock
    private PedidosProyectoService pedidosProyectoService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getPedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrPedidos> result = null;
        try{
            PrPedidos prPedidos = new PrPedidos();
            Mockito.when(pedidosProyectoService.getPedido(Mockito.anyInt(),Mockito.any())).thenReturn(prPedidos);
            result=pedidoController.getPedido(0);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }
    @Test
    public void getAllPedidosTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrPedidos>> result = null;

        try{
            List<PrPedidos> prPedidos = new ArrayList<>();
            prPedidos.add(new PrPedidos());
            Mockito.when(pedidosProyectoService.getAllPedidos(Mockito.anyInt(),Mockito.any())).thenReturn(prPedidos);
            result=pedidoController.getAllPedidos(0);
        } catch (Exception e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertFalse(result.getBody().isEmpty());
    }

    @Test
    public void setBajaPedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> result;
        try{
            Mockito.doNothing().when(pedidosProyectoService).deletePedido(Mockito.anyInt(),Mockito.any());
            result = pedidoController.setBajaPedido(0);
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        }catch (Exception e){
            Assert.fail();
        }
    }
    @Test
    public void createPedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrPedidos> result = null;
        MultipartFile multipartFile = new MockMultipartFile("data", "test.pdf", "text/plain", "some other type".getBytes());

        try{
            PrPedidos pedidos = new PrPedidos();
            pedidos.setId(0);
            Mockito.when(pedidosProyectoService.createPedido(Mockito.any(),Mockito.any(),Mockito.anyString()))
                    .thenReturn(pedidos);
            result=pedidoController.createPedido("", multipartFile);
        } catch (Exception e) {
            Assert.fail();
        }
        Assert.assertNotNull(result.getBody());
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    @Test
    public void setBajaPedidosTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<Integer>> result;
        try{
            Mockito.doNothing().when(pedidosProyectoService).deletePedidos(Mockito.anyList(),Mockito.any());
            result=pedidoController.setBajaPedidos(new ArrayList<>());
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        }catch (Exception e){
            Assert.fail();
        }
    }

    @Test
    public void descargaPedidoTest(){
        MockSecurityTest.mockSecurity();
        Resource resource = Mockito.mock(Resource.class);
        ResponseEntity<InputStreamSource> result=null;
        try{
            Mockito.when(pedidosProyectoService.descargaFicheroPedido(Mockito.anyInt(),Mockito.anyString())).
                    thenReturn(resource);
            result =pedidoController.descargaPedido(1);

        } catch (IntranetException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    @Test
    public void altaPedidosTest() {
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrPedidos>> result = null;
        List<PrPedidos> prPedidos = new ArrayList<>();
        prPedidos.add(new PrPedidos());
        try{
            Mockito.when(pedidosProyectoService.createPedidos(Mockito.anyList(),Mockito.anyString())).
                    thenReturn(prPedidos);
            result=pedidoController.altaPedidos(prPedidos);
        }catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
    }
    @Test
    public void updatePedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> result = null;
        MultipartFile multipartFile = new MockMultipartFile("data", "test.pdf", "text/plain", "some other type".getBytes());


        try{
            PrPedidos prPedidos = new PrPedidos();
            Mockito.doNothing().when(pedidosProyectoService).updatePedido(Mockito.any(),Mockito.any(),Mockito.anyString());
            result=pedidoController.updatePedido("", multipartFile);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());

    }

    @Test
    public void getPedidoVacioTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrPedidos> result = null;

        try{
            result = pedidoController.getPedidoVacio();
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void activarPedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<Integer> result;
        try{
            Mockito.doNothing().when(pedidosProyectoService).activarPedido(Mockito.anyInt(),Mockito.any());
            result = pedidoController.activarPedido(0);
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        }catch (Exception e){
            Assert.fail();
        }
    }
}
