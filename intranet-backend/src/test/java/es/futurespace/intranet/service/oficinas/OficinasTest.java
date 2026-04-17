package es.futurespace.intranet.service.oficinas;

import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.repository.oficinas.OficinasRepository;
import es.futurespace.intranet.utils.constants.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OficinasTest {

    @Mock
    private OficinasRepository oficinasRepository;

    @InjectMocks
    private OficinasServiceImpl oficinasService;

    private List<CtOficinas> mockList;

    @BeforeEach
    void setUp() {
        mockList = List.of(new CtOficinas(), new CtOficinas());
    }

    @Test
    void getAllOffices_whenVistaOrigenIsDocuments_shouldCallFindAll() {
        // Arrange
        when(oficinasRepository.findAll()).thenReturn(mockList);

        // Act
        List<CtOficinas> result = oficinasService.getAllOffices(Constants.DOCUMENTS);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(oficinasRepository, times(1)).findAll();
        verify(oficinasRepository, never()).getEmployeesOffices();
    }

    @Test
    void getAllOffices_whenVistaOrigenIsEmpleados_shouldCallGetEmployeesOffices() {
        // Arrange
        when(oficinasRepository.getEmployeesOffices()).thenReturn(mockList);

        // Act
        List<CtOficinas> result = oficinasService.getAllOffices(Constants.EMPLEADOS);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(oficinasRepository, times(1)).getEmployeesOffices();
        verify(oficinasRepository, never()).findAll();
    }

    @Test
    void getAllOffices_whenVistaOrigenIsUnknown_shouldReturnEmptyList() {
        // Act
        List<CtOficinas> result = oficinasService.getAllOffices("OTRO");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(oficinasRepository, never()).findAll();
        verify(oficinasRepository, never()).getEmployeesOffices();
    }

    @Test
    void getAllOffices_whenRepositoryThrowsException_shouldPropagateException() {
        // Arrange
        when(oficinasRepository.findAll()).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                oficinasService.getAllOffices(Constants.DOCUMENTS)
        );

        assertEquals("DB error", exception.getMessage());
        verify(oficinasRepository, times(1)).findAll();
    }
}