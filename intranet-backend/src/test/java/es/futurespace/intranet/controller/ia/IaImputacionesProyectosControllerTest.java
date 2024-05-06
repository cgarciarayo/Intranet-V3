package es.futurespace.intranet.controller.ia;

import static org.junit.jupiter.api.Assertions.*;

import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.service.ia.IaImputacionesProyectosService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class IaImputacionesProyectosControllerTest {

    @InjectMocks
    private IaImputacionesProyectosController iaImputacionesProyectosController;

    @Mock
    private IaImputacionesProyectosService imputacionesProyectosService;

    /*@Test
    public void testObtenerImputacionesPorProyecto() {
        Integer idProyectoPadre = 16;
        List<IaImputacionesProyectos> imputacionesEsperadas = new ArrayList<>();
        imputacionesEsperadas.add(new IaImputacionesProyectos());

        when(imputacionesProyectosService.obtenerImputacionesPorProyecto(idProyectoPadre)).thenReturn(imputacionesEsperadas);

        List<IaImputacionesProyectos> resultado = imputacionesProyectosService.obtenerImputacionesPorProyecto(idProyectoPadre);

        assertNotNull(resultado);
        assertEquals(imputacionesEsperadas.size(), resultado.size());
        System.out.println("Resultado: " + resultado);
    }

    @Test
    public void testObtenerTotalImputacionesPorProyecto() {
        Integer idProyectoPadre = 16;
        int cantidadEsperada = 5; // Supongamos que esperamos 5 imputaciones

        when(imputacionesProyectosService.obtenerTotalImputacionesPorProyecto(idProyectoPadre)).thenReturn(cantidadEsperada);

        int totalImputaciones = imputacionesProyectosService.obtenerTotalImputacionesPorProyecto(idProyectoPadre);

        assertEquals(cantidadEsperada, totalImputaciones);
        System.out.println(totalImputaciones);
    }

    @Test
    public void testExistImputacionesByProyectoPadre(){
        Integer idProyectoPadre = 2;
        when(imputacionesProyectosService.existByProyectoPadre(idProyectoPadre)).thenReturn(true);

        boolean exists = imputacionesProyectosService.existByProyectoPadre(idProyectoPadre);

        assertTrue(exists);
        System.out.println("Respuesta de existImputacionesByProyectoPadre: " + true);
    }*/


    /*@Test
    public void testNotExistImputacionesByProyectoPadre() {
        Integer idProyectoPadre = 16;
        boolean result = imputacionesProyectosService.existImputacionesByProyectoPadre(idProyectoPadre);

        System.out.println("Resultado de existencia de imputaciones para el proyecto padre con id " + idProyectoPadre + ": " + (result ? "Hay imputaciones" : "No hay imputaciones"));
    }*/


    /*@Test
    public void testNotExistImputacionesByProyectoPadre() {
        Integer idProyectoPadre = 16;
        boolean result = !imputacionesProyectosService.existByProyectoPadre(idProyectoPadre);

        System.out.println("Resultado de existencia de imputaciones para el proyecto padre con id " + idProyectoPadre + ": " + (result ? "No hay imputaciones" : "Hay imputaciones"));
    }



     @Test
    public void testGetAllImputacionesProyectos() {
        List<IaImputacionesProyectos> mockedList = new ArrayList<>();
        when(imputacionesProyectosService.findAll()).thenReturn(mockedList);

        ResponseEntity<List<IaImputacionesProyectos>> response = iaImputacionesProyectosController.getAllImputacionesProyectos();

        verify(imputacionesProyectosService, times(1)).findAll();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        System.out.println("Lista de imputaciones proyectos: " + response.getBody());
    }

   @Test
    public void testNotExistImputacionesByProyectoPadre() {
        Integer idProyectoPadre = 1;
        when(imputacionesProyectosService.existByProyectoPadre(idProyectoPadre)).thenReturn(false);

        ResponseEntity<Boolean> response = iaImputacionesProyectosController.existImputacionesByProyectoPadre(idProyectoPadre);

        verify(imputacionesProyectosService, times(1)).existByProyectoPadre(idProyectoPadre);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody());

        System.out.println("Respuesta de existImputacionesByProyectoPadre: " + response.getBody());
    }

    @Test
    public void testExistImputacionesByProyectoPadre(){
        Integer idProyectoPadre = 1;
        when(imputacionesProyectosService.existByProyectoPadre(idProyectoPadre)).thenReturn(true);

        boolean exists = imputacionesProyectosService.existByProyectoPadre(idProyectoPadre);

        assertTrue(exists);
        System.out.println("Respuesta de existImputacionesByProyectoPadre: " + exists);
    }

    @Test
    public void getImputacionProyectoById_Found() {
        Integer id = 1;
        IaImputacionesProyectos imputacion = new IaImputacionesProyectos();
        when(imputacionesProyectosService.findById(id)).thenReturn(Optional.of(imputacion));

        ResponseEntity<IaImputacionesProyectos> response = iaImputacionesProyectosController.getImputacionProyectoById(id);

        verify(imputacionesProyectosService).findById(id);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(imputacion, response.getBody());

        System.out.println("Respuesta de existImputacionesByProyectoPadre: " + response.getBody());
    }*/
}

