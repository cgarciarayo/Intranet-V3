package es.futurespace.intranet.controller.proyectos;

import es.futurespace.intranet.controller.proyectos.PedidoController;
import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.proyectos.PedidosProyectoService;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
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
            result=pedidoController.getPedido(Integer.valueOf(0));
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody() != null);
    }
    @Test
    public void getAllPedidosTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<List<PrPedidos>> result = null;

        try{
            List<PrPedidos> prPedidos = new ArrayList<>();
            prPedidos.add(new PrPedidos());
            Mockito.when(pedidosProyectoService.getAllPedidos(Mockito.anyInt(),Mockito.any())).thenReturn(prPedidos);
            result=pedidoController.getAllPedidos(Integer.valueOf(0));
        } catch (Exception e){
            Assert.fail();
        }

        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());
    }

    @Test
    @Ignore
    public void altaPedidoTest(){

        MockSecurityTest.mockSecurity();
        ResponseEntity<String> result = null;
        try{
            String nombreFichero = StringUtils.EMPTY;
            Mockito.when(pedidosProyectoService.subidaNombreFicheroGuardado(Mockito.any())).thenReturn(nombreFichero);
           // result=pedidoController.altaPedido(multipartFile);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(!result.getBody().isEmpty());

    }

    @Test
    @Ignore
    public void descargaPedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<InputStreamSource> result=null;
        String urlFichero=StringUtils.EMPTY;

        try{
            //fallo aqui
            Mockito.when(pedidosProyectoService.descargaFicheroGuardadPorNombre(Mockito.any())).thenReturn(null);
            result =pedidoController.descargaPedido(urlFichero);
        } catch (IOException e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertNotNull(result.getBody());
    }

    @Test
    public void updatePedidoTest(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<PrPedidos> result = null;

        try{
            PrPedidos prPedidos = new PrPedidos();
            Mockito.when(pedidosProyectoService.updatePedido(Mockito.any(),Mockito.any())).thenReturn(prPedidos);
            result=pedidoController.updatePedido(new PrPedidos());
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

}
