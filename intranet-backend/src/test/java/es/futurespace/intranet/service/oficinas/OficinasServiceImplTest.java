package es.futurespace.intranet.service.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.repository.oficinas.OficinasRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class OficinasServiceImplTest {
    @Mock
    private OficinasRepository repository;

    @InjectMocks
    private OficinasServiceImpl service;
    private CtOficinas oficina;
    private List<CtOficinas> listaOficinas;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        oficina = new CtOficinas();
        oficina.setIdOficina(2);
        oficina.setNombre("Rigoberto Office");


        listaOficinas = new ArrayList<>();

    }

    /** Test para mostrar las oficinas **/
    @Test
    void testGetAllOffices() {
        /** Caso para el if **/
        when(repository.findAll()).thenReturn(listaOficinas);
        assertEquals(listaOficinas,service.getAllOffices("cmDocumentos"));

        /** Caso para el else-if **/
        when(repository.getEmployeesOffices()).thenReturn(listaOficinas);
        assertEquals(listaOficinas,service.getAllOffices("empleados"));
    }

    /** Test para mostrar las oficinas por idOficina **/
    @Test
    void testGetOfficeById() {
        repository.save(oficina);
        when(repository.getOne(oficina.getIdOficina())).thenReturn(oficina);
        assertEquals(oficina, repository.getOne(oficina.getIdOficina()));
    }
}