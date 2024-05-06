package es.futurespace.intranet.controller.mantenimiento;

import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.mantenimiento.UbicacionesService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class UbicacionesControllerTest {
    @InjectMocks
    private UbicacionesController ubicacionesController;

    @Mock
    private UbicacionesService ubicacionesService;

    @Test
    public void testGetUbicaciones() {
        MockSecurityTest.mockSecurity();
        UbicacionesDTO ubicaciones = new UbicacionesDTO();
        ResponseEntity<UbicacionesDTO> result  = null;

        try {
            Mockito.when(ubicacionesService.getUbicaciones())
                    .thenReturn(ubicaciones);
            result = ubicacionesController.getUbicaciones();
        } catch (IntranetException e) {
            Assertions.fail();
        }

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertNotNull(result.getBody());
    }

}