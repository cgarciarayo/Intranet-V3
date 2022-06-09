package es.futurespace.intranet.service.solicitudes;

import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.solicitudes.SolicitudesSobreesfuerzoRepository;
import es.futurespace.intranet.service.email.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class SolicitudesServiceImplTest {
    @Mock
    private SolicitudesSobreesfuerzoRepository solicitudesSobreesfuerzoRepository;
    private EmpleadosRepository empleadosRepository;
    private EmailService emailService;


    @InjectMocks
    private SolicitudesServiceImpl solicitudesService;
    private List<EmDiasSobreesfuerzo> emDiasSobreesfuerzoList;
    private Integer ESTADO_PENDIENTE = 1;
    private EmDiasSobreesfuerzo emDiasSobreesfuerzo;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);

        emDiasSobreesfuerzoList = new ArrayList<>();
        emDiasSobreesfuerzo = new EmDiasSobreesfuerzo();

        emDiasSobreesfuerzo.setIdSolicitudSE(1);
        emDiasSobreesfuerzo.setIdCiaEmpleado(9195);
        emDiasSobreesfuerzo.setIdCiaSolicitor(9198);
        emDiasSobreesfuerzo.setNumeroDias(12);
        emDiasSobreesfuerzo.setJustificacion("si");
        emDiasSobreesfuerzo.setIdEstado(3);
        emDiasSobreesfuerzo.setFechaAlta(Timestamp.valueOf("2022-04-10 23:59:59"));
        emDiasSobreesfuerzo.setFechaModi(Timestamp.valueOf("2022-05-10 23:59:59"));
        emDiasSobreesfuerzo.setIdCiaUsuarioModi(9195);


    }

    /*@Test
    void getSolicitudesSobreesfuerzoPendienteValidar() throws IntranetException {
        this.solicitudesService.checkAdminPermissions();
        when(solicitudesSobreesfuerzoRepository.getSolicitudesSobreesfuerzoByIdEstado(ESTADO_PENDIENTE)).thenReturn(emDiasSobreesfuerzoList);

        assertEquals(emDiasSobreesfuerzoList,solicitudesService.getSolicitudesSobreesfuerzoPendienteValidar());
    }*/

    @Test
    void validarSolicitudSobreesfuerzo() {
    }

    /** TEST DEL METODO "save" **/
    @Test
    void testSave() {
        solicitudesSobreesfuerzoRepository.save(emDiasSobreesfuerzo);
        when(solicitudesSobreesfuerzoRepository.getOne(emDiasSobreesfuerzo.getIdSolicitudSE())).thenReturn(emDiasSobreesfuerzo);
        assertEquals(emDiasSobreesfuerzo, solicitudesSobreesfuerzoRepository.getOne(emDiasSobreesfuerzo.getIdSolicitudSE()));

    }
}