package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.repository.fichajes.EmDatosSesionRepository;
import junit.framework.TestCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Date;

import static org.mockito.Mockito.when;

public class EmDatosSesionServiceImplTest extends TestCase {

    @Mock
    private EmDatosSesionRepository emDatosSesionRepository;

    @InjectMocks
    private EmDatosSesionServiceImpl serviceEmDatosSesion;

    private Integer idCiaEmpleado;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        idCiaEmpleado = 9198;

    }

    @Test
    public void testGetUltimoInicioSesion() {
        Date auxDate = new Date(System.currentTimeMillis());
        when(emDatosSesionRepository.getUltimoInicioSesion(idCiaEmpleado)).thenReturn(auxDate);
        assertEquals(auxDate, serviceEmDatosSesion.getUltimoInicioSesion(idCiaEmpleado));
    }

    @Test
    public void testUpdateUltimaFecha() {
    }

    @Test
    public void testPrimeraIncorporacion() {
    }
}