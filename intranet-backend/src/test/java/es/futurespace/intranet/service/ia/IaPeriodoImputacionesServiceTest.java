package es.futurespace.intranet.service.ia;

import es.futurespace.intranet.dto.ia.IAsPasadasDTO;
import es.futurespace.intranet.dto.ia.ImputacionesProyectoDTO;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
import es.futurespace.intranet.repository.ia.IaPeriodoImputacionesRepository;
import es.futurespace.intranet.repository.ia.PeriodoImputacionesRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Ignore;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
@PrepareForTest({SecurityUtils.class, AuthoritiesConstants.class})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
class IaPeriodoImputacionesServiceTest {

    @Mock
    IaPeriodoImputacionesRepository iaPeriodoImputacionesRepository;



    @InjectMocks
    private IaPeriodoImputacionesServiceImpl iaPeriodoImputacionesService;
    private List<IAsPasadasDTO> iAsPasadasDTOList;
    private List<IaPeriodoImputaciones> iaPeriodoImputacionesList;
    private IAsPasadasDTO iAsPasadasDTO;
    private List<ImputacionesProyectoDTO> imputacionesProyectoDTOList;
    private Date fecha;





    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        iaPeriodoImputacionesList = new ArrayList<>();
        iAsPasadasDTOList = new ArrayList<>();
        iAsPasadasDTO = new IAsPasadasDTO();
         fecha = new Date(System.currentTimeMillis());
        iAsPasadasDTO.setIdCiaEmpleado(1);
        iAsPasadasDTO.setFechaInicio(fecha);
        iAsPasadasDTO.setFechaFin(fecha);
        iAsPasadasDTO.setEstadoImputacion("2");

        PowerMockito.mockStatic(SecurityUtils.class);
        when(SecurityUtils.getCurrentUserLogin()).thenReturn("PeriodoImputacion");





    }

    @Test
    void getData() {
        when(iaPeriodoImputacionesRepository.getIAsEmployeeBetween(1,fecha,fecha)).thenReturn(iaPeriodoImputacionesList);
        assertEquals(iAsPasadasDTOList,iaPeriodoImputacionesService.getData(1,fecha,fecha, Collections.singletonList(2)));

        /** Caso para el else-if **/
        when(iaPeriodoImputacionesRepository.getIAsEmployeeDateState(1,fecha,fecha, Collections.singletonList(2)));
        assertEquals(iAsPasadasDTOList,iaPeriodoImputacionesService.getData(1,fecha,fecha, Collections.singletonList(2)));
            }

    /** Test Periodo de imputación "GetALL" **/
    @Test

    void testGetAll() {
        when(iaPeriodoImputacionesRepository.findAll()).thenReturn(iaPeriodoImputacionesList);
        assertEquals(iaPeriodoImputacionesList,iaPeriodoImputacionesService.getAll());

    }

    @Test
    void getDataWithOutDates() {
        when(iaPeriodoImputacionesRepository.findAllIasEmployee(1));
        assertEquals(iaPeriodoImputacionesList,iaPeriodoImputacionesService.getDataWithOutDates(1, Collections.singletonList(2)));
    }

    @Test
    void getIaAdmin() {
    }

    @Test
    void getImputacionesByPeriodAndState() {
    }

    @Test
    void validateIAByIdImputacionProyecto() {
    }
}