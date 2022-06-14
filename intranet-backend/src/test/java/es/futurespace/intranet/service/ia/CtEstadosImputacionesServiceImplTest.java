package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.repository.ia.CtEstadosImputacionesRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class CtEstadosImputacionesServiceImplTest {
    @Mock
    private CtEstadosImputacionesRepository ctEstadosImputacionesRepository;


    @InjectMocks
    private CtEstadosImputacionesServiceImpl service;
    private List<CtEstadosImputaciones> listaEstadosImputacion;
    private CtEstadosImputaciones ctEstadosImputaciones;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);

        listaEstadosImputacion = new ArrayList<>();
        ctEstadosImputaciones = new CtEstadosImputaciones();
        ctEstadosImputaciones.setIdEstadoImputacion(1);
        ctEstadosImputaciones.setNombre("Javier Vindel");
        listaEstadosImputacion.add(ctEstadosImputaciones);

    }
/** Test del modulo de IA "GetAll" **/
    @Test
    void testgetAll() {
        when(ctEstadosImputacionesRepository.findAll()).thenReturn(listaEstadosImputacion);
        assertEquals(listaEstadosImputacion,service.getAll());
    }
}