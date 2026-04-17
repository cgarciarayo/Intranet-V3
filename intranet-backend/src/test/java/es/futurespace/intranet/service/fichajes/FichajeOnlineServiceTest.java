package es.futurespace.intranet.service.fichajes;

import es.futurespace.intranet.security.AuthenticatedUser;
import org.springframework.data.util.Pair;
import es.futurespace.intranet.dto.fichajes.AcFichajesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.excel.ConsultaFichajesExcelView;
import es.futurespace.intranet.excel.ConsultaHorasTotalesExcelView;
import es.futurespace.intranet.excel.ConsultaHorasTotalesMesCompletoExcelView;
import es.futurespace.intranet.excel.DesgloseMensualExcelView;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.fichajes.AcFichajesErroneosRepository;
import es.futurespace.intranet.repository.fichajes.AcFichajesHRepository;
import es.futurespace.intranet.repository.fichajes.AcFichajesRepository;
import es.futurespace.intranet.repository.fichajes.AcHorasTotalesRepository;
import es.futurespace.intranet.repository.ia.IaImputacionesHorasRepository;
import es.futurespace.intranet.repository.mantenimiento.EmpleadosRepository;
import es.futurespace.intranet.repository.oficinas.OficinasRepository;
import es.futurespace.intranet.service.mantenimiento.empleados.EmpleadosService;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.constants.FichajesConstants;
import es.futurespace.intranet.utils.enums.ProcedenciaEnum;
import es.futurespace.intranet.utils.enums.TipoFichajesEnum;
import jakarta.persistence.Tuple;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

import static java.util.Date.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import es.futurespace.intranet.utils.enums.ErroresEnum;
@ExtendWith(MockitoExtension.class)
class FichajeOnlineServiceTest {

    @Mock private AcFichajesRepository acFichajesRepository;
    @Mock private AcFichajesErroneosRepository acFichajesErroneosRepository;
    @Mock private AcHorasTotalesRepository acHorasTotalesRepository;
    @Mock private ConsultaFichajesExcelView consultaFichajesExcelView;
    @Mock private ConsultaHorasTotalesExcelView consultaHorasTotalesExcelView;
    @Mock private DesgloseMensualExcelView desgloseMensualExcelView;
    @Mock private EmpleadosService empleadosService;
    @Mock private EmpleadosRepository empleadosRepository;
    @Mock private ConsultaHorasTotalesMesCompletoExcelView consultaHorasTotalesMesCompletoExcelView;
    @Mock private IaImputacionesHorasRepository iaImputacionesHorasRepository;
    @Mock private OficinasRepository oficinasRepository;
    @Mock private AcFichajesHRepository acFichajesHRepository;
    @Mock private FichajesCron fichajesCron;

    @InjectMocks
    private FichajeOnlineServiceImpl service;

    private static final Integer ID_EMPLEADO = 123;
    private static final Integer ID_PROCEDENCIA_ONLINE = 1;

    private AcFichajes fichaje(int tipo, Date hora) {
        AcFichajes f = new AcFichajes();
        f.setHoraFichaje(hora);

        AcTipoFichaje tf = new AcTipoFichaje();
        tf.setTipoFichaje(tipo);
        f.setAcTipoFichaje(tf);

        AcTipoProcedencia proc = new AcTipoProcedencia();
        proc.setIdProcedencia(ID_PROCEDENCIA_ONLINE);
        f.setAcTipoProcedencia(proc);

        return f;
    }

    private EmEmpleados empleado(String email) {
        EmEmpleados e = new EmEmpleados();
        e.setIdCiaEmpleado(ID_EMPLEADO);
        e.setEmail(email);
        e.setNombre("Nombre");
        e.setPrimerApellido("Apellido1");
        e.setSegundoApellido("Apellido2");
        return e;
    }

    private java.sql.Date fechaSql;

    @BeforeEach
    void setUp() {
        fechaSql = java.sql.Date.valueOf("2026-04-15");
    }


    // =========================================================
    // Helpers
    // =========================================================

    private AcFichajes fichaje(Long idFichaje, int tipoFichaje, int idProcedencia, String hhmm) {
        AcFichajes f = new AcFichajes();
        f.setIdFichaje(Math.toIntExact(idFichaje));
        f.setIdCiaEmpleado(123);

        AcTipoFichaje tipo = new AcTipoFichaje();
        tipo.setTipoFichaje(tipoFichaje);
        f.setAcTipoFichaje(tipo);

        AcTipoProcedencia proc = new AcTipoProcedencia();
        proc.setIdProcedencia(idProcedencia);
        f.setAcTipoProcedencia(proc);

        f.setHoraFichaje(toDate(fechaSql.toLocalDate(), LocalTime.parse(hhmm)));
        return f;
    }

    private AcFichajes fichajeConSegundos(Long idFichaje, int tipoFichaje, int idProcedencia, int h, int m, int s) {
        AcFichajes f = new AcFichajes();
        f.setIdFichaje(Math.toIntExact(idFichaje));
        f.setIdCiaEmpleado(123);

        AcTipoFichaje tipo = new AcTipoFichaje();
        tipo.setTipoFichaje(tipoFichaje);
        f.setAcTipoFichaje(tipo);

        AcTipoProcedencia proc = new AcTipoProcedencia();
        proc.setIdProcedencia(idProcedencia);
        f.setAcTipoProcedencia(proc);

        LocalDateTime ldt = LocalDateTime.of(fechaSql.toLocalDate(), LocalTime.of(h, m, s));
        f.setHoraFichaje(java.util.Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant()));
        return f;
    }

    private java.util.Date toDate(LocalDate date, LocalTime time) {
        return from(
                ZonedDateTime.of(date, time, ZoneId.systemDefault()).toInstant()
        );
    }

    @Test
    void setNewFichajeOnline_deberiaGuardarSiNoHayUltimoFichaje() throws Exception {
        AcFichajes saved = new AcFichajes();
        saved.setIdFichaje(10);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO),
                    eq(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()),
                    any(Pageable.class)))
                    .thenReturn(Collections.emptyList());

            when(acFichajesRepository.save(any(AcFichajes.class))).thenReturn(saved);

            AcFichajes result = service.setNewFichajeOnline(
                    ID_EMPLEADO,
                    TipoFichajesEnum.CONEXION.getNombreTipoFichajes()
            );

            assertNotNull(result);
            assertEquals(10, result.getIdFichaje());
            verify(acFichajesRepository).save(any(AcFichajes.class));
        }
    }
    @Test
    void setNewFichajeOnline_deberiaLanzarExcepcionSiTipoNoReconocido() {
        IntranetException ex = assertThrows(
                IntranetException.class,
                () -> service.setNewFichajeOnline(ID_EMPLEADO, "TIPO_INVALIDO")
        );

        assertNotNull(ex);
        verify(acFichajesRepository, never()).save(any());
    }

    @Test
    void setNewFichajeOnline_deberiaLanzarExcepcionSiYaEstaConectado() {
        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), new Date());

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO),
                    eq(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()),
                    any(Pageable.class)))
                    .thenReturn(List.of(ultimo));

            assertThrows(
                    IntranetException.class,
                    () -> service.setNewFichajeOnline(
                            ID_EMPLEADO,
                            TipoFichajesEnum.CONEXION.getNombreTipoFichajes()
                    )
            );

            verify(acFichajesRepository, never()).save(any());
        }
    }
    
    @Test
    void setNewFichajeOnline_deberiaLanzarExcepcionSiYaEstaDesconectado() {
        AcFichajes ultimo = fichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje(), new Date());

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO),
                    eq(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()),
                    any(Pageable.class)))
                    .thenReturn(List.of(ultimo));

            assertThrows(
                    IntranetException.class,
                    () -> service.setNewFichajeOnline(
                            ID_EMPLEADO,
                            TipoFichajesEnum.DESCONEXION.getNombreTipoFichajes()
                    )
            );

            verify(acFichajesRepository, never()).save(any());
        }
    }

    @Test
    void setNewFichajeOnline_deberiaLanzarExcepcionSiYaEstaEnPausa() {
        AcFichajes ultimo = fichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje(), new Date());

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO),
                    eq(ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()),
                    any(Pageable.class)))
                    .thenReturn(List.of(ultimo));

            assertThrows(
                    IntranetException.class,
                    () -> service.setNewFichajeOnline(
                            ID_EMPLEADO,
                            TipoFichajesEnum.PAUSA.getNombreTipoFichajes()
                    )
            );

            verify(acFichajesRepository, never()).save(any());
        }
    }

    @Test
    void setNewFichajeOnline_deberiaGuardarSiCambioDeEstadoEsValido() throws Exception {
        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), new Date());

        AcFichajes saved = new AcFichajes();
        saved.setIdFichaje(22);

        try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO), anyInt(), any(Pageable.class)))
                    .thenReturn(List.of(ultimo));

            when(acFichajesRepository.save(any(AcFichajes.class))).thenReturn(saved);

            AcFichajes result = service.setNewFichajeOnline(
                    ID_EMPLEADO,
                    TipoFichajesEnum.PAUSA.getNombreTipoFichajes()
            );

            assertNotNull(result);
            assertEquals(22, result.getIdFichaje());

            verify(acFichajesRepository).save(any(AcFichajes.class));
        }
    }

    @Test
    void getLastConnexion_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.empty());

            assertThrows(
                    IntranetException.class,
                    () -> service.getLastConnexion(ID_EMPLEADO, ID_PROCEDENCIA_ONLINE)
            );

            verifyNoInteractions(acFichajesRepository);
        }
    }

    @Test
    void getLastConnexion_deberiaDevolverNullSiNoHayFichajes() throws Exception {
        EmEmpleados empleado = empleado("test@test.com");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.of(empleado));

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO),
                    eq(ID_PROCEDENCIA_ONLINE),
                    any(Pageable.class)))
                    .thenReturn(Collections.emptyList());

            AcFichajes result = service.getLastConnexion(ID_EMPLEADO, ID_PROCEDENCIA_ONLINE);

            assertNull(result);
        }
    }

    @Test
    void getLastConnexion_deberiaDevolverUltimoFichaje() throws Exception {
        EmEmpleados empleado = empleado("test@test.com");
        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), new Date());

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.of(empleado));

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaEmpleadoIdProcedencia(
                    eq(ID_EMPLEADO),
                    eq(ID_PROCEDENCIA_ONLINE),
                    any(Pageable.class)))
                    .thenReturn(List.of(ultimo));

            AcFichajes result = service.getLastConnexion(ID_EMPLEADO, ID_PROCEDENCIA_ONLINE);

            assertNotNull(result);
            assertEquals(ultimo, result);
        }
    }

    @Test
    void getLastConnectionDateByType_deberiaLanzarExcepcionSiEmpleadoNoExiste() {
        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.empty());

            assertThrows(
                    IntranetException.class,
                    () -> service.getLastConnectionDateByType(
                            ID_EMPLEADO,
                            ID_PROCEDENCIA_ONLINE,
                            TipoFichajesEnum.CONEXION.getIdTipoFichaje()
                    )
            );

            verify(empleadosRepository).findByIdCiaEmpleado(ID_EMPLEADO);
            verifyNoInteractions(acFichajesRepository);
        }
    }

    @Test
    void getLastConnectionDateByType_deberiaDevolverNullSiNoHayFichaje() throws Exception {
        EmEmpleados empleado = empleado("test@test.com");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.of(empleado));

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaIdProcedenciaIdTipoFichaje(
                    ID_EMPLEADO,
                    ID_PROCEDENCIA_ONLINE,
                    TipoFichajesEnum.CONEXION.getIdTipoFichaje()))
                    .thenReturn(null);

            Date result = service.getLastConnectionDateByType(
                    ID_EMPLEADO,
                    ID_PROCEDENCIA_ONLINE,
                    TipoFichajesEnum.CONEXION.getIdTipoFichaje()
            );

            assertNull(result);
        }
    }
    @Test
    void getLastConnectionDateByType_deberiaDevolverHoraDelUltimoFichajeSiNoHaySustitucion() throws Exception {
        EmEmpleados empleado = empleado("test@test.com");
        Date fecha = new Date();
        AcFichajes ultimo = fichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje(), fecha);

        try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.of(empleado));

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaIdProcedenciaIdTipoFichaje(
                    ID_EMPLEADO,
                    ID_PROCEDENCIA_ONLINE,
                    TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()))
                    .thenReturn(ultimo);

            Date result = service.getLastConnectionDateByType(
                    ID_EMPLEADO,
                    ID_PROCEDENCIA_ONLINE,
                    TipoFichajesEnum.DESCONEXION.getIdTipoFichaje()
            );

            assertEquals(fecha, result);
        }
    }

    @Test
    void getLastConnectionDateByType_deberiaUsarPrimerFichajeDePeriodoSiUltimoEsConexion() throws Exception {
        EmEmpleados empleado = empleado("test@test.com");
        Date fechaUltima = new Date(System.currentTimeMillis() - 10_000);
        Date fechaSustituta = new Date(System.currentTimeMillis() - 5_000);

        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), fechaUltima);
        AcFichajes sustituto = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), fechaSustituta);

        Page<AcFichajes> page = new PageImpl<>(List.of(sustituto));

        try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosRepository.findByIdCiaEmpleado(ID_EMPLEADO))
                    .thenReturn(Optional.of(empleado));

            when(acFichajesRepository.obtenerUltimoAcFichajesPorIdCiaIdProcedenciaIdTipoFichaje(
                    ID_EMPLEADO,
                    ID_PROCEDENCIA_ONLINE,
                    TipoFichajesEnum.CONEXION.getIdTipoFichaje()))
                    .thenReturn(ultimo);

            when(acFichajesRepository.obtenerPrimerFichajeDePeriodo(
                    any(Pageable.class),
                    eq(ID_EMPLEADO),
                    eq(ID_PROCEDENCIA_ONLINE)))
                    .thenReturn(page);

            Date result = service.getLastConnectionDateByType(
                    ID_EMPLEADO,
                    ID_PROCEDENCIA_ONLINE,
                    TipoFichajesEnum.CONEXION.getIdTipoFichaje()
            );

            assertEquals(fechaSustituta, result);
        }
    }

    @Test
    void getConnectionTimestamp_deberiaDevolver0SiNoHayUltimoFichaje() throws Exception {
        when(acFichajesRepository.findUltimoFichajeGlobalHastaAhora(ID_EMPLEADO)).thenReturn(null);

        Long result = service.getConnectionTimestamp(ID_EMPLEADO);

        assertEquals(0L, result);
    }

    @Test
    void getConnectionTimestamp_deberiaDevolver0SiUltimoEsDesconexion() throws Exception {
        AcFichajes ultimo = fichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje(), new Date());

        when(acFichajesRepository.findUltimoFichajeGlobalHastaAhora(ID_EMPLEADO)).thenReturn(ultimo);

        Long result = service.getConnectionTimestamp(ID_EMPLEADO);

        assertEquals(0L, result);
    }

    @Test
    void getConnectionTimestamp_deberiaCalcularConEventosDeHoySiHayEntradaHoy() throws Exception {
        Date now = new Date();
        Date h1 = new Date(now.getTime() - 60 * 60 * 1000); // hace 1h
        Date h2 = new Date(now.getTime() - 30 * 60 * 1000); // hace 30m

        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), h1);
        List<AcFichajes> fichajesHoy = new ArrayList<>(List.of(
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), h1),
                fichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje(), h2)
        ));

        when(acFichajesRepository.findUltimoFichajeGlobalHastaAhora(ID_EMPLEADO)).thenReturn(ultimo);
        when(acFichajesRepository.findFichajesDelDia(ID_EMPLEADO)).thenReturn(fichajesHoy);

        Long result = service.getConnectionTimestamp(ID_EMPLEADO);

        assertTrue(result >= 29 * 60 * 1000);
        assertTrue(result <= 31 * 60 * 1000);
    }

    @Test
    void getConnectionTimestamp_deberiaUsarEntradaAbiertaSiNoHayEntradaHoy() throws Exception {
        Date now = new Date();
        Date ayer = new Date(now.getTime() - 3 * 60 * 60 * 1000);
        Date pausa = new Date(now.getTime() - 2 * 60 * 60 * 1000);
        Date reanuda = new Date(now.getTime() - 60 * 60 * 1000);

        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), reanuda);
        AcFichajes entradaAbierta = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), ayer);

        List<AcFichajes> eventos = List.of(
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), ayer),
                fichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje(), pausa),
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), reanuda)
        );

        when(acFichajesRepository.findUltimoFichajeGlobalHastaAhora(ID_EMPLEADO)).thenReturn(ultimo);
        when(acFichajesRepository.findFichajesDelDia(ID_EMPLEADO)).thenReturn(Collections.emptyList());
        when(acFichajesRepository.findEntradaAbiertaOnline(ID_EMPLEADO, ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()))
                .thenReturn(entradaAbierta);
        when(acFichajesRepository.cogerFichajesAPartirHoraFichaje(ID_EMPLEADO, ayer)).thenReturn(eventos);

        Long result = service.getConnectionTimestamp(ID_EMPLEADO);

        // tramo1: ayer -> pausa = 1h
        // tramo2: reanuda -> now = 1h
        assertTrue(result >= 119 * 60 * 1000);
        assertTrue(result <= 121 * 60 * 1000);
    }

    @Test
    void getConnectionTimestamp_deberiaUsarFallbackPrimeraEntradaAyerSiNoHayEntradaAbierta() throws Exception {
        Date now = new Date();
        Date inicio = new Date(now.getTime() - 90 * 60 * 1000);

        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), inicio);
        AcFichajes primeraEntradaAyer = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), inicio);

        List<AcFichajes> eventos = List.of(
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), inicio)
        );

        when(acFichajesRepository.findUltimoFichajeGlobalHastaAhora(ID_EMPLEADO)).thenReturn(ultimo);
        when(acFichajesRepository.findFichajesDelDia(ID_EMPLEADO)).thenReturn(Collections.emptyList());
        when(acFichajesRepository.findEntradaAbiertaOnline(ID_EMPLEADO, ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()))
                .thenReturn(null);
        when(acFichajesRepository.findPrimeraEntradaAyer(ID_EMPLEADO)).thenReturn(primeraEntradaAyer);
        when(acFichajesRepository.cogerFichajesAPartirHoraFichaje(ID_EMPLEADO, inicio)).thenReturn(eventos);

        Long result = service.getConnectionTimestamp(ID_EMPLEADO);

        assertTrue(result >= 89 * 60 * 1000);
        assertTrue(result <= 91 * 60 * 1000);
    }

    @Test
    void getConnectionTimestamp_deberiaIgnorarEventosFuturos() throws Exception {
        Date now = new Date();
        Date inicio = new Date(now.getTime() - 30 * 60 * 1000);
        Date futuro = new Date(now.getTime() + 60 * 60 * 1000);

        AcFichajes ultimo = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), inicio);
        AcFichajes entradaAbierta = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), inicio);

        List<AcFichajes> eventos = List.of(
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), inicio),
                fichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje(), futuro)
        );

        when(acFichajesRepository.findUltimoFichajeGlobalHastaAhora(ID_EMPLEADO)).thenReturn(ultimo);
        when(acFichajesRepository.findFichajesDelDia(ID_EMPLEADO)).thenReturn(Collections.emptyList());
        when(acFichajesRepository.findEntradaAbiertaOnline(ID_EMPLEADO, ProcedenciaEnum.FICHAJE_ONLINE.getIdProcedencia()))
                .thenReturn(entradaAbierta);
        when(acFichajesRepository.cogerFichajesAPartirHoraFichaje(ID_EMPLEADO, inicio)).thenReturn(eventos);

        Long result = service.getConnectionTimestamp(ID_EMPLEADO);

        assertTrue(result >= 29 * 60 * 1000);
        assertTrue(result <= 31 * 60 * 1000);
    }

    @Test
    void calcularTiempoConectado_deberiaSumarTramosCorrectamente() throws Exception {
        Date now = new Date();
        Date t1 = new Date(now.getTime() - 120 * 60 * 1000); // -120
        Date t2 = new Date(now.getTime() - 90 * 60 * 1000);  // -90
        Date t3 = new Date(now.getTime() - 60 * 60 * 1000);  // -60
        Date t4 = new Date(now.getTime() - 30 * 60 * 1000);  // -30

        List<AcFichajes> eventos = List.of(
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), t1),
                fichaje(TipoFichajesEnum.PAUSA.getIdTipoFichaje(), t2),
                fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), t3),
                fichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje(), t4)
        );

        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("calcularTiempoConectado", List.class, Date.class);
        method.setAccessible(true);

        Long result = (Long) method.invoke(service, eventos, now);

        // 30 min + 30 min = 60 min
        assertEquals(60 * 60 * 1000L, result);
    }

    @Test
    void calcularTiempoConectado_deberiaDevolver0SiListaVacia() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("calcularTiempoConectado", List.class, Date.class);
        method.setAccessible(true);

        Long result = (Long) method.invoke(service, Collections.emptyList(), new Date());

        assertEquals(0L, result);
    }

    @Test
    void getAllFichajesErroneosByFechas_deberiaLanzarExcepcionSiFechaInicioEsNull() {
        Date fechaFin = new Date();

        assertThrows(
                IntranetException.class,
                () -> service.getAllFichajesErroneosByFechas(null, fechaFin, "user")
        );

        verify(acFichajesErroneosRepository, never()).obtenerFichajesErroneosEntreFechas(any(), any());
    }

    @Test
    void getAllFichajesErroneosByFechas_deberiaDevolverLista() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        List<AcFichajesErroneos> esperada = List.of(
                new AcFichajesErroneos(),
                new AcFichajesErroneos()
        );

        try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(acFichajesErroneosRepository.obtenerFichajesErroneosEntreFechas(fechaInicio, fechaFin))
                    .thenReturn(esperada);

            List<AcFichajesErroneos> result =
                    service.getAllFichajesErroneosByFechas(fechaInicio, fechaFin, "user");

            assertEquals(2, result.size());
            assertEquals(esperada, result);

            verify(acFichajesErroneosRepository)
                    .obtenerFichajesErroneosEntreFechas(fechaInicio, fechaFin);
        }
    }
    @Test
    void getAllHorasTotalesByFechasAndId_desgloseFalse_deberiaAgruparPorMes() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-10");
        Date fechaFin = java.sql.Date.valueOf("2026-04-20");

        EmEmpleados emp = empleado("ana@test.com");
        emp.setNombre("Ana");
        emp.setPrimerApellido("García");
        emp.setSegundoApellido("López");

        AcFichajesHorasTotales d1 = new AcFichajesHorasTotales();
        d1.setFechaJornada(java.sql.Date.valueOf("2026-04-10"));
        d1.setTiempoTotal(3600);

        AcFichajesHorasTotales d2 = new AcFichajesHorasTotales();
        d2.setFechaJornada(java.sql.Date.valueOf("2026-04-11"));
        d2.setTiempoTotal(7200);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosService.findEmpleadosByIdsCia(List.of(ID_EMPLEADO)))
                    .thenReturn(List.of(emp));

            when(acHorasTotalesRepository.obtenerHorasTotalesPorFechasIdCiaEmpleado(any(), any(), eq(ID_EMPLEADO)))
                    .thenReturn(List.of(d1, d2));

            List<AcFichajesHorasTotalesDTO> result = service.getAllHorasTotalesByFechasAndId(
                    fechaInicio,
                    fechaFin,
                    List.of(ID_EMPLEADO),
                    false,
                    "user"
            );

            assertEquals(1, result.size());

            AcFichajesHorasTotalesDTO dto = result.get(0);
            assertEquals(ID_EMPLEADO, dto.getIdCiaEmpleado());
            assertEquals("Ana García López", dto.getNombreCompleto());
            assertEquals(10800, dto.getTiempoTotal());
            assertNotNull(dto.getTiempoMes());
            assertFalse(dto.getTiempoMes().isEmpty());
        }
    }
    @Test
    void getAllHorasTotalesByFechasAndId_desgloseTrue_deberiaDevolverTiempoDia() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-10");
        Date fechaFin = java.sql.Date.valueOf("2026-04-20");

        EmEmpleados emp = empleado("ana@test.com");
        emp.setNombre("Ana");
        emp.setPrimerApellido("García");
        emp.setSegundoApellido("López");

        AcFichajesHorasTotales d1 = new AcFichajesHorasTotales();
        d1.setFechaJornada(java.sql.Date.valueOf("2026-04-10"));
        d1.setTiempoTotal(3600);

        try (MockedStatic<SecurityUtils> securityMock = mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosService.findEmpleadosByIdsCia(List.of(ID_EMPLEADO))).thenReturn(List.of(emp));
            when(acHorasTotalesRepository.obtenerHorasTotalesPorFechasIdCiaEmpleado(
                    fechaInicio, fechaFin, ID_EMPLEADO))
                    .thenReturn(List.of(d1));

            List<AcFichajesHorasTotalesDTO> result = service.getAllHorasTotalesByFechasAndId(
                    fechaInicio,
                    fechaFin,
                    List.of(ID_EMPLEADO),
                    true,
                    "user"
            );

            assertEquals(1, result.size());

            AcFichajesHorasTotalesDTO dto = result.get(0);
            assertEquals(3600, dto.getTiempoTotal());
            assertNotNull(dto.getTiempoDia());
            assertEquals(1, dto.getTiempoDia().size());
            assertEquals("Ana García López", dto.getNombreCompleto());
        }
    }

    @Test
    void getAllHorasTotalesByFechasAndId_conIdListVacia_deberiaUsarGetAllEmployees() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        EmEmpleados emp = empleado("ana@test.com");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL))
                    .thenReturn(List.of(emp));

            when(acHorasTotalesRepository.obtenerHorasTotalesPorFechasIdCiaEmpleado(
                    fechaInicio, fechaFin, ID_EMPLEADO))
                    .thenReturn(Collections.emptyList());

            List<AcFichajesHorasTotalesDTO> result = service.getAllHorasTotalesByFechasAndId(
                    fechaInicio,
                    fechaFin,
                    Collections.emptyList(),
                    true,
                    "user"
            );

            assertEquals(1, result.size());
            verify(empleadosService).getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL);
            verify(empleadosService, never()).findEmpleadosByIdsCia(any());
        }
    }

    @Test
    void calculateTiempoTotal_deberiaSumarTodosLosTiempos() throws Exception {
        AcFichajesHorasTotales d1 = new AcFichajesHorasTotales();
        d1.setTiempoTotal(3600);

        AcFichajesHorasTotales d2 = new AcFichajesHorasTotales();
        d2.setTiempoTotal(7200);

        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("calculateTiempoTotal", List.class);
        method.setAccessible(true);

        Integer result = (Integer) method.invoke(service, List.of(d1, d2));

        assertEquals(10800, result);
    }

    @Test
    void calculateTiempoTotal_deberiaDevolver0SiListaVacia() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("calculateTiempoTotal", List.class);
        method.setAccessible(true);

        Integer result = (Integer) method.invoke(service, Collections.emptyList());

        assertEquals(0, result);
    }

    @Test
    void calculateTiempoMes_deberiaAgruparPorMesEnUnSoloMes() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        AcFichajesHorasTotales d1 = new AcFichajesHorasTotales();
        d1.setFechaJornada(java.sql.Date.valueOf("2026-04-10"));
        d1.setTiempoTotal(3600);

        AcFichajesHorasTotales d2 = new AcFichajesHorasTotales();
        d2.setFechaJornada(java.sql.Date.valueOf("2026-04-20"));
        d2.setTiempoTotal(1800);

        Method method = FichajeOnlineServiceImpl.class.getDeclaredMethod(
                "calculateTiempoMes", Date.class, Date.class, List.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Pair<String, Integer>> result =
                (List<Pair<String, Integer>>) method.invoke(service, fechaInicio, fechaFin, List.of(d1, d2));

        assertEquals(1, result.size());
        assertEquals(5400, result.get(0).getSecond());
        assertNotNull(result.get(0).getFirst());
    }

    @Test
    void calculateTiempoMes_deberiaAgruparPorVariosMesesIncluyendoMesSinDatos() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-10");
        Date fechaFin = java.sql.Date.valueOf("2026-06-05");

        AcFichajesHorasTotales abril = new AcFichajesHorasTotales();
        abril.setFechaJornada(java.sql.Date.valueOf("2026-04-15"));
        abril.setTiempoTotal(3600);

        AcFichajesHorasTotales junio = new AcFichajesHorasTotales();
        junio.setFechaJornada(java.sql.Date.valueOf("2026-06-01"));
        junio.setTiempoTotal(7200);

        Method method = FichajeOnlineServiceImpl.class.getDeclaredMethod(
                "calculateTiempoMes", Date.class, Date.class, List.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Pair<String, Integer>> result =
                (List<Pair<String, Integer>>) method.invoke(service, fechaInicio, fechaFin, List.of(abril, junio));

        assertEquals(3, result.size());
        assertEquals(3600, result.get(0).getSecond());
        assertEquals(0, result.get(1).getSecond());
        assertEquals(7200, result.get(2).getSecond());
    }

    @Test
    void getHorasTotalesExcel_conDesgloseTrue_deberiaUsarVistaConsultaHorasTotales() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        AcFichajesHorasTotalesDTO dto = new AcFichajesHorasTotalesDTO();
        dto.setIdCiaEmpleado(ID_EMPLEADO);

        EmEmpleados emp = empleado("ana@test.com");
        emp.setNombre("Ana");
        emp.setPrimerApellido("García");
        emp.setSegundoApellido("López");

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);
        HttpServletResponse response = mock(HttpServletResponse.class);

        doReturn(List.of(dto)).when(spyService).getAllHorasTotalesByFechasAndId(
                fechaInicio, fechaFin, List.of(ID_EMPLEADO), true, "user");

        when(empleadosService.findEmpleadoByIdCia(ID_EMPLEADO)).thenReturn(emp);

        ModelAndView mv = spyService.getHorasTotalesExcel(
                List.of(ID_EMPLEADO), fechaInicio, fechaFin, true, response, "user");

        assertNotNull(mv);
        assertEquals(consultaHorasTotalesExcelView, mv.getView());
        verify(response).setHeader("Content-Disposition", "attachment; filename=\"ConsultaHorasTotales.xlsx\"");

        @SuppressWarnings("unchecked")
        List<AcFichajesHorasTotalesDTO> contenido =
                (List<AcFichajesHorasTotalesDTO>) mv.getModel().get("contenido");

        assertEquals(1, contenido.size());
        assertEquals("Ana García López", contenido.get(0).getNombreCompleto());
        assertEquals(fechaInicio, contenido.get(0).getFechaInicio());
        assertEquals(fechaFin, contenido.get(0).getFechaFin());
    }

    @Test
    void getHorasTotalesExcel_conDesgloseFalse_deberiaUsarVistaDesgloseMensual() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);

        doReturn(Collections.emptyList()).when(spyService).getAllHorasTotalesByFechasAndId(
                fechaInicio, fechaFin, List.of(ID_EMPLEADO), false, "user");

        HttpServletResponse response = mock(HttpServletResponse.class);
        ModelAndView mv = spyService.getHorasTotalesExcel(
                List.of(ID_EMPLEADO), fechaInicio, fechaFin, false, response, "user");

        assertNotNull(mv);
        assertEquals(desgloseMensualExcelView, mv.getView());
        verify(response).setHeader("Content-Disposition", "attachment; filename=\"DesgloseMensual.xlsx\"");
    }

    @Test
    void getHorasTotalesExcel_conIdListVacia_deberiaTomarTodosLosEmpleados() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        EmEmpleados emp = empleado("ana@test.com");

        AcFichajesHorasTotalesDTO dto = new AcFichajesHorasTotalesDTO();
        dto.setIdCiaEmpleado(ID_EMPLEADO);

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL))
                .thenReturn(List.of(emp));

        doReturn(List.of(dto)).when(spyService).getAllHorasTotalesByFechasAndId(
                fechaInicio, fechaFin, List.of(ID_EMPLEADO), true, "user");

        when(empleadosService.findEmpleadoByIdCia(ID_EMPLEADO)).thenReturn(emp);

        ModelAndView mv = spyService.getHorasTotalesExcel(
                Collections.emptyList(), fechaInicio, fechaFin, true, response, "user");

        assertNotNull(mv);
        verify(empleadosService).getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL);
    }

    @Test
    void getHorasTotalesExcel_siGetAllHorasTotalesLanzaExcepcion_deberiaDevolverModeloVacio() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);
        HttpServletResponse response = mock(HttpServletResponse.class);

        doThrow(new IntranetException("Error de prueba")).when(spyService).getAllHorasTotalesByFechasAndId(
                fechaInicio, fechaFin, List.of(ID_EMPLEADO), true, "user");

        ModelAndView mv = spyService.getHorasTotalesExcel(
                List.of(ID_EMPLEADO), fechaInicio, fechaFin, true, response, "user");

        assertNotNull(mv);
        assertEquals(consultaHorasTotalesExcelView, mv.getView());
        assertTrue(mv.getModel().isEmpty() || !mv.getModel().containsKey("contenido"));
    }

    @Test
    void getHorasMesCompleto_ambitoTodos_deberiaConstruirModeloYNombreFichero() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        LocalDate fechaInicioLocal = LocalDate.of(2026, 4, 1);
        LocalDate fechaFinLocal = fechaInicioLocal.with(TemporalAdjusters.lastDayOfMonth());
        Date fechaFin = from(fechaFinLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());

        AcFichajesHorasTotalesDTO dto = new AcFichajesHorasTotalesDTO();
        dto.setIdCiaEmpleado(ID_EMPLEADO);

        EmEmpleados emp = empleado("ana@test.com");
        emp.setNombre("Ana");
        emp.setPrimerApellido("García");
        emp.setSegundoApellido("López");
        emp.setIdOficina(5);

        CtOficinas oficina = new CtOficinas();
        oficina.setIdOficina(5);

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserUidCia).thenReturn(ID_EMPLEADO);

            when(empleadosRepository.getAllIdCiaEmpleadosConFichaje(fechaInicioLocal, fechaFinLocal))
                    .thenReturn(List.of(ID_EMPLEADO));

            doReturn(List.of(dto)).when(spyService).getAllHorasTotalesByFechasAndId(
                    fechaInicio, fechaFin, List.of(ID_EMPLEADO), true, "user");

            when(empleadosService.findEmpleadoByIdCia(ID_EMPLEADO)).thenReturn(emp);
            when(iaImputacionesHorasRepository.fechasPeriodoVacaciones(fechaInicio, fechaFin, ID_EMPLEADO))
                    .thenReturn(Collections.emptyList());
            when(acFichajesRepository.obtenerObservacionesPorEmpleadosYRangoTupla(ID_EMPLEADO, fechaInicio, fechaFin))
                    .thenReturn(Collections.emptyList());
            when(acHorasTotalesRepository.obtenerRegistroHistrico(ID_EMPLEADO, fechaInicio, fechaFin))
                    .thenReturn(Collections.emptyList());

            when(oficinasRepository.getEmployeesOffices()).thenReturn(List.of(oficina));
            when(empleadosRepository.getIdTipoDiaNativa(any(java.sql.Date.class), eq(5))).thenReturn(1);

            HttpServletResponse response = mock(HttpServletResponse.class);
            ModelAndView mv = spyService.getHorasMesCompleto(fechaInicio, "TODOS", response, "user");

            assertNotNull(mv);
            assertEquals(consultaHorasTotalesMesCompletoExcelView, mv.getView());
            verify(response).setHeader(eq("Content-Disposition"),
                    contains("attachment; filename=\"DesgloseMensualFichajes_Abril_2026.xlsx\""));

            assertTrue(mv.getModel().containsKey("contenido"));
            assertTrue(mv.getModel().containsKey("vacaciones"));
            assertTrue(mv.getModel().containsKey("empleadoYOficina"));
            assertTrue(mv.getModel().containsKey("oficinas"));
            assertTrue(mv.getModel().containsKey("observaciones"));
            assertTrue(mv.getModel().containsKey("historico"));
        }
    }

    @Test
    void getHorasMesCompleto_ambitoPropio_deberiaUsarUsuarioActual() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        LocalDate fechaInicioLocal = LocalDate.of(2026, 4, 1);
        LocalDate fechaFinLocal = fechaInicioLocal.with(TemporalAdjusters.lastDayOfMonth());
        Date fechaFin = from(fechaFinLocal.atStartOfDay(ZoneId.systemDefault()).toInstant());

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserUidCia).thenReturn(ID_EMPLEADO);

            doReturn(Collections.emptyList()).when(spyService).getAllHorasTotalesByFechasAndId(
                    fechaInicio, fechaFin, List.of(ID_EMPLEADO), true, "user");

            when(oficinasRepository.getEmployeesOffices()).thenReturn(Collections.emptyList());

            HttpServletResponse response = mock(HttpServletResponse.class);
            ModelAndView mv = spyService.getHorasMesCompleto(fechaInicio, "PROPIO", response, "user");

            assertNotNull(mv);
            verify(empleadosRepository, never()).getAllIdCiaEmpleadosConFichaje(any(), any());
        }
    }

    @Test
    void getHorasMesCompleto_deberiaMapearObservacionesHistoricoYVacaciones() throws Exception {
        java.sql.Date fechaInicio = java.sql.Date.valueOf(LocalDate.of(2026, 4, 1));
        LocalDate fechaInicioLocal = LocalDate.of(2026, 4, 1);
        LocalDate fechaFinLocal = fechaInicioLocal.with(TemporalAdjusters.lastDayOfMonth());

        AcFichajesHorasTotalesDTO dto = new AcFichajesHorasTotalesDTO();
        dto.setIdCiaEmpleado(ID_EMPLEADO);

        EmEmpleados emp = empleado("ana@test.com");
        emp.setIdOficina(5);

        // Para observaciones/histórico: el servicio usa Date.class y luego toInstant()
        Date fechaObs = Date.from(
                LocalDate.of(2026, 4, 10)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );

        Date fechaHist = Date.from(
                LocalDate.of(2026, 4, 11)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );

        Tuple tupleObs = mock(Tuple.class);
        when(tupleObs.get(0, Date.class)).thenReturn(fechaObs);
        when(tupleObs.get(1, String.class)).thenReturn("Obs test");

        Tuple tupleHist = mock(Tuple.class);
        when(tupleHist.get(0, Date.class)).thenReturn(fechaHist);
        when(tupleHist.get(1, Integer.class)).thenReturn(123);

        // Para vacaciones: aquí tu servicio termina tratando esos valores como java.sql.Date
        Tuple tupleVac = mock(Tuple.class);
        when(tupleVac.get(0, Date.class)).thenReturn(java.sql.Date.valueOf("2026-04-14"));
        when(tupleVac.get(1, Date.class)).thenReturn(java.sql.Date.valueOf("2026-04-15"));

        CtOficinas oficina = new CtOficinas();
        oficina.setIdOficina(5);

        FichajeOnlineServiceImpl spyService = Mockito.spy(service);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserUidCia).thenReturn(ID_EMPLEADO);

            when(empleadosRepository.getAllIdCiaEmpleadosConFichaje(fechaInicioLocal, fechaFinLocal))
                    .thenReturn(List.of(ID_EMPLEADO));

            doReturn(List.of(dto)).when(spyService).getAllHorasTotalesByFechasAndId(
                    any(), any(), eq(List.of(ID_EMPLEADO)), eq(true), eq("user"));

            when(empleadosService.findEmpleadoByIdCia(ID_EMPLEADO)).thenReturn(emp);

            when(iaImputacionesHorasRepository.fechasPeriodoVacaciones(any(), any(), eq(ID_EMPLEADO)))
                    .thenReturn(List.of(tupleVac));
            when(acFichajesRepository.obtenerObservacionesPorEmpleadosYRangoTupla(eq(ID_EMPLEADO), any(), any()))
                    .thenReturn(List.of(tupleObs));
            when(acHorasTotalesRepository.obtenerRegistroHistrico(eq(ID_EMPLEADO), any(), any()))
                    .thenReturn(List.of(tupleHist));

            when(oficinasRepository.getEmployeesOffices()).thenReturn(List.of(oficina));
            when(empleadosRepository.getIdTipoDiaNativa(any(java.sql.Date.class), eq(5))).thenReturn(1);

            HttpServletResponse response = mock(HttpServletResponse.class);
            ModelAndView mv = spyService.getHorasMesCompleto(fechaInicio, "TODOS", response, "user");

            @SuppressWarnings("unchecked")
            Map<Integer, List<Date>> vacaciones =
                    (Map<Integer, List<Date>>) mv.getModel().get("vacaciones");

            @SuppressWarnings("unchecked")
            Map<Integer, Map<LocalDate, String>> observaciones =
                    (Map<Integer, Map<LocalDate, String>>) mv.getModel().get("observaciones");

            @SuppressWarnings("unchecked")
            Map<Integer, Map<LocalDate, Integer>> historico =
                    (Map<Integer, Map<LocalDate, Integer>>) mv.getModel().get("historico");

            assertEquals(2, vacaciones.get(ID_EMPLEADO).size());
            assertEquals("Obs test", observaciones.get(ID_EMPLEADO).get(LocalDate.of(2026, 4, 10)));
            assertEquals(123, historico.get(ID_EMPLEADO).get(LocalDate.of(2026, 4, 11)));
        }
    }

    @Test
    void getConsultaExcel_conListaVacia_deberiaUsarTodosLosEmpleados() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        List<EmEmpleados> empleados = List.of(empleado("a@test.com"));
        when(empleadosService.getAllEmployees(true, FichajesConstants.FICHAJES_LITERAL))
                .thenReturn(empleados);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ModelAndView mv = service.getConsultaExcel(Collections.emptyList(), fechaInicio, fechaFin, response);

        assertNotNull(mv);
        assertEquals(consultaFichajesExcelView, mv.getView());
        verify(response).setHeader("Content-Disposition", "attachment; filename=\"fichajesPorEmpleado.xlsx\"");
        assertEquals(empleados, mv.getModel().get("contenido"));
        assertTrue(mv.getModel().containsKey(FichajesConstants.FECHA_INPUT));
    }

    @Test
    void getConsultaExcel_conContenido_deberiaUsarListaRecibida() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        Date fechaFin = java.sql.Date.valueOf("2026-04-30");

        AcFichajes fichaje = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), new Date());
        List<org.springframework.data.util.Pair<org.springframework.data.util.Pair<Integer, String>, List<AcFichajes>>> contenido = List.of(
        );
        HttpServletResponse response = mock(HttpServletResponse.class);
        ModelAndView mv = service.getConsultaExcel(contenido, fechaInicio, fechaFin, response);

        assertNotNull(mv);
        assertEquals(contenido, mv.getModel().get("contenido"));
    }

    @Test
    void validateList_deberiaLanzarExcepcionSiHayIdsRepetidos() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("validateList", List.class);
        method.setAccessible(true);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            InvocationTargetException ex = assertThrows(
                    InvocationTargetException.class,
                    () -> method.invoke(service, List.of(1, 2, 2))
            );

            assertTrue(ex.getCause() instanceof IntranetException);
        }
    }

    @Test
    void validateList_noDeberiaLanzarExcepcionSiListaEsValida() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("validateList", List.class);
        method.setAccessible(true);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            assertDoesNotThrow(() -> method.invoke(service, List.of(1, 2, 3)));
        }
    }

    @Test
    void validateDatesParameters_deberiaLanzarExcepcionSiFechaInicioEsNull() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("validateDatesParameters", Date.class, Date.class);
        method.setAccessible(true);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            InvocationTargetException ex = assertThrows(
                    InvocationTargetException.class,
                    () -> method.invoke(service, null, java.sql.Date.valueOf("2026-04-10"))
            );

            assertTrue(ex.getCause() instanceof IntranetException);
        }
    }

    @Test
    void validateDatesParameters_deberiaLanzarExcepcionSiFechaInicioEsPosteriorAHoy() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("validateDatesParameters", Date.class, Date.class);
        method.setAccessible(true);

        LocalDate tomorrow = LocalDate.now().plusDays(1);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            InvocationTargetException ex = assertThrows(
                    InvocationTargetException.class,
                    () -> method.invoke(service, java.sql.Date.valueOf(tomorrow), java.sql.Date.valueOf(tomorrow))
            );

            assertTrue(ex.getCause() instanceof IntranetException);
        }
    }

    @Test
    void validateDatesParameters_deberiaLanzarExcepcionSiFechaInicioEsPosteriorAFechaFin() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("validateDatesParameters", Date.class, Date.class);
        method.setAccessible(true);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            InvocationTargetException ex = assertThrows(
                    InvocationTargetException.class,
                    () -> method.invoke(
                            service,
                            java.sql.Date.valueOf("2026-04-20"),
                            java.sql.Date.valueOf("2026-04-10"))
            );

            assertTrue(ex.getCause() instanceof IntranetException);
        }
    }

    @Test
    void validateDatesParameters_noDeberiaLanzarExcepcionSiFechasSonValidas() throws Exception {
        Method method = FichajeOnlineServiceImpl.class
                .getDeclaredMethod("validateDatesParameters", Date.class, Date.class);
        method.setAccessible(true);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            assertDoesNotThrow(() -> method.invoke(
                    service,
                    java.sql.Date.valueOf(LocalDate.now().minusDays(5)),
                    java.sql.Date.valueOf(LocalDate.now())
            ));
        }
    }

    @Test
    void getLastConnectionByType_paraTipos1o2_deberiaUsarUltimaHoraDelDia() throws Exception {
        AcFichajes ultimo = fichaje(TipoFichajesEnum.DESCONEXION.getIdTipoFichaje(), new Date());
        when(acFichajesRepository.obtenerUltimaHoraDelDia(ID_EMPLEADO)).thenReturn(List.of(ultimo));

        AcFichajes result = service.getLastConnectionByType(ID_EMPLEADO, 1);

        assertEquals(ultimo, result);
        verify(acFichajesRepository).obtenerUltimaHoraDelDia(ID_EMPLEADO);
        verify(acFichajesRepository, never()).obtenerPrimerFichajeDelDia(anyInt(), anyInt());
    }

    @Test
    void getLastConnectionByType_paraTipo0_deberiaUsarPrimerFichajeDelDia() throws Exception {
        AcFichajes primero = fichaje(TipoFichajesEnum.CONEXION.getIdTipoFichaje(), new Date());
        when(acFichajesRepository.obtenerPrimerFichajeDelDia(ID_EMPLEADO, 0)).thenReturn(List.of(primero));

        AcFichajes result = service.getLastConnectionByType(ID_EMPLEADO, 0);

        assertEquals(primero, result);
        verify(acFichajesRepository).obtenerPrimerFichajeDelDia(ID_EMPLEADO, 0);
        verify(acFichajesRepository, never()).obtenerUltimaHoraDelDia(anyInt());
    }

    @Test
    void getLastConnectionByType_deberiaDevolverNullSiNoHayResultados() throws Exception {
        when(acFichajesRepository.obtenerUltimaHoraDelDia(ID_EMPLEADO)).thenReturn(Collections.emptyList());

        AcFichajes result = service.getLastConnectionByType(ID_EMPLEADO, 1);

        assertNull(result);
    }

    @Test
    void getEntradasSalidasSemana_deberiaValidarYDelegar() throws Exception {
        Date fechaInicio = java.sql.Date.valueOf(LocalDate.now().minusDays(7));
        Date fechaFin = java.sql.Date.valueOf(LocalDate.now());

        List<Object[]> esperada = Collections.singletonList(new Object[]{"x"});

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            when(empleadosService.findEmpleadoByIdCia(ID_EMPLEADO)).thenReturn(empleado("test@test.com"));
            when(acFichajesRepository.findEntradasSalidasSemana(
                    eq(ID_EMPLEADO),
                    any(java.sql.Date.class),
                    any(java.sql.Date.class)))
                    .thenReturn(esperada);

            List<Object[]> result = service.getEntradasSalidasSemana(fechaInicio, fechaFin, ID_EMPLEADO);

            assertEquals(esperada, result);
            verify(empleadosService).findEmpleadoByIdCia(ID_EMPLEADO);
            verify(acFichajesRepository).findEntradasSalidasSemana(
                    eq(ID_EMPLEADO),
                    eq(new java.sql.Date(fechaInicio.getTime())),
                    eq(new java.sql.Date(fechaFin.getTime())));
        }
    }

    @Test
    void getEntradasSalidasSemana_deberiaLanzarExcepcionSiFechasInvalidas() {
        Date fechaInicio = java.sql.Date.valueOf(LocalDate.now().plusDays(1));
        Date fechaFin = java.sql.Date.valueOf(LocalDate.now().plusDays(2));

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            assertThrows(IntranetException.class,
                    () -> service.getEntradasSalidasSemana(fechaInicio, fechaFin, ID_EMPLEADO));

            verifyNoInteractions(empleadosService);
            verify(acFichajesRepository, never()).findEntradasSalidasSemana(anyInt(), any(), any());
        }
    }

    @Test
    void getHorasTotalesSemana_deberiaDelegarEnRepositorio() throws Exception {
        java.sql.Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        java.sql.Date fechaFin = java.sql.Date.valueOf("2026-04-07");

        List<Object[]> esperada = Collections.singletonList(new Object[]{"ok"});

        when(acHorasTotalesRepository.findHorasTotalesSemana(ID_EMPLEADO, fechaInicio, fechaFin))
                .thenReturn(esperada);

        List<Object[]> result = service.getHorasTotalesSemana(fechaInicio, fechaFin, ID_EMPLEADO);

        assertEquals(esperada, result);
    }

    @Test
    void getHorasTotalesSemana_deberiaLanzarIntranetExceptionSiRepositorioFalla() {
        java.sql.Date fechaInicio = java.sql.Date.valueOf("2026-04-01");
        java.sql.Date fechaFin = java.sql.Date.valueOf("2026-04-07");

        when(acHorasTotalesRepository.findHorasTotalesSemana(ID_EMPLEADO, fechaInicio, fechaFin))
                .thenThrow(new RuntimeException("boom"));

        assertThrows(IntranetException.class,
                () -> service.getHorasTotalesSemana(fechaInicio, fechaFin, ID_EMPLEADO));
    }

    @Test
    void guardarFichajesSemanaMisFichajes_deberiaLanzarExcepcionSiDescansoEsNegativo() {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setFecha(java.sql.Date.valueOf("2026-04-14"));
        dto.setDescansoManual(-1L);
        dto.setObservaciones("justificación");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser mockUser = mock(AuthenticatedUser.class);
            when(mockUser.getUid()).thenReturn(999);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(mockUser);

            when(acFichajesRepository.findFichajesDiaMisFichajes(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Collections.emptyList());
            when(acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Optional.empty());

            assertThrows(IntranetException.class,
                    () -> service.guardarFichajesSemanaMisFichajes(ID_EMPLEADO, List.of(dto)));
        }
    }

    @Test
    void guardarFichajesSemanaMisFichajes_deberiaLanzarExcepcionSiDescansoSupera24Horas() {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setFecha(java.sql.Date.valueOf("2026-04-14"));
        dto.setDescansoManual(24L * 3600L + 1);
        dto.setObservaciones("justificación");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser mockUser = mock(AuthenticatedUser.class);
            when(mockUser.getUid()).thenReturn(999);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(mockUser);

            when(acFichajesRepository.findFichajesDiaMisFichajes(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Collections.emptyList());
            when(acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Optional.empty());

            assertThrows(IntranetException.class,
                    () -> service.guardarFichajesSemanaMisFichajes(ID_EMPLEADO, List.of(dto)));
        }
    }

    @Test
    void guardarFichajesSemanaMisFichajes_deberiaGuardarDescansoNuevoYRecalcular() throws Exception {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setFecha(java.sql.Date.valueOf("2026-04-14"));
        dto.setDescansoManual(600L);
        dto.setObservaciones("ajuste descanso");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser mockUser = mock(AuthenticatedUser.class);
            when(mockUser.getUid()).thenReturn(999);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(mockUser);

            when(acFichajesRepository.findFichajesDiaMisFichajes(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Collections.emptyList());
            when(acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Optional.empty());
            when(acFichajesRepository.updateObservacionesDiaNative(ID_EMPLEADO, dto.getFecha(), "ajuste descanso", 999))
                    .thenReturn(0);

            service.guardarFichajesSemanaMisFichajes(ID_EMPLEADO, List.of(dto));

            ArgumentCaptor<AcFichajesHorasTotales> captor =
                    ArgumentCaptor.forClass(AcFichajesHorasTotales.class);
            verify(acHorasTotalesRepository).save(captor.capture());

            AcFichajesHorasTotales guardado = captor.getValue();
            assertEquals(ID_EMPLEADO, guardado.getIdCiaEmpleado());
            assertEquals(dto.getFecha(), guardado.getFechaJornada());
            assertEquals(600, guardado.getDescansoManual());

            verify(acFichajesRepository).updateObservacionesDiaNative(
                    ID_EMPLEADO, dto.getFecha(), "ajuste descanso", 999);
            verify(fichajesCron).recalcularHorasTotalesDiaManual(ID_EMPLEADO, dto.getFecha().toLocalDate());
        }
    }

    @Test
    void guardarFichajesSemanaMisFichajes_deberiaActualizarObservacionesSiHayCambioRealYObsInformada() throws Exception {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setFecha(java.sql.Date.valueOf("2026-04-14"));
        dto.setDescansoManual(600L);
        dto.setObservaciones("motivo cambio");

        AcFichajesHorasTotales existente = new AcFichajesHorasTotales();
        existente.setIdCiaEmpleado(ID_EMPLEADO);
        existente.setFechaJornada(dto.getFecha());
        existente.setDescansoManual(100);

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser mockUser = mock(AuthenticatedUser.class);
            when(mockUser.getUid()).thenReturn(999);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(mockUser);

            when(acFichajesRepository.findFichajesDiaMisFichajes(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Collections.emptyList());
            when(acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Optional.of(existente));
            when(acFichajesRepository.updateObservacionesDiaNative(ID_EMPLEADO, dto.getFecha(), "motivo cambio", 999))
                    .thenReturn(1);

            service.guardarFichajesSemanaMisFichajes(ID_EMPLEADO, List.of(dto));

            verify(acHorasTotalesRepository).save(any(AcFichajesHorasTotales.class));
            verify(acFichajesRepository).updateObservacionesDiaNative(ID_EMPLEADO, dto.getFecha(), "motivo cambio", 999);
            verify(fichajesCron).recalcularHorasTotalesDiaManual(ID_EMPLEADO, dto.getFecha().toLocalDate());
        }
    }

    @Test
    void guardarFichajesSemanaMisFichajes_deberiaLanzarIntranetExceptionSiFallaRecalculo() throws Exception {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setFecha(java.sql.Date.valueOf("2026-04-14"));
        dto.setDescansoManual(600L);
        dto.setObservaciones("ajuste descanso");

        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser mockUser = mock(AuthenticatedUser.class);
            when(mockUser.getUid()).thenReturn(999);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(mockUser);

            when(acFichajesRepository.findFichajesDiaMisFichajes(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Collections.emptyList());
            when(acHorasTotalesRepository.findByIdCiaEmpleadoAndFechaJornada(ID_EMPLEADO, dto.getFecha()))
                    .thenReturn(Optional.empty());

            doThrow(new RuntimeException("boom"))
                    .when(fichajesCron).recalcularHorasTotalesDiaManual(ID_EMPLEADO, dto.getFecha().toLocalDate());

            assertThrows(IntranetException.class,
                    () -> service.guardarFichajesSemanaMisFichajes(ID_EMPLEADO, List.of(dto)));
        }
    }

    // =========================================================
    // getPrimeraEntradaDia
    // =========================================================

    @Test
    void getPrimeraEntradaDia_deberiaDevolverLaPrimeraEntrada_tipo0o6() {
        AcFichajes f1 = fichaje(1L, 0, 2, "09:30");
        AcFichajes f2 = fichaje(2L, 6, 5, "08:15");
        AcFichajes f3 = fichaje(3L, 1, 2, "14:00");
        AcFichajes f4 = fichaje(4L, 0, 2, "08:45");

        AcFichajes result = ReflectionTestUtils.invokeMethod(
                service, "getPrimeraEntradaDia", List.of(f1, f2, f3, f4)
        );

        assertNotNull(result);
        assertEquals(2, result.getIdFichaje());
    }

    @Test
    void getPrimeraEntradaDia_deberiaDevolverNull_siNoHayEntradas() {
        AcFichajes f1 = fichaje(1L, 1, 2, "14:00");
        AcFichajes f2 = fichaje(2L, 3, 2, "18:00");
        AcFichajes f3 = fichaje(3L, 7, 5, "19:00");

        AcFichajes result = ReflectionTestUtils.invokeMethod(
                service, "getPrimeraEntradaDia", List.of(f1, f2, f3)
        );

        assertNull(result);
    }


    // =========================================================
    // getUltimaSalidaDia
    // =========================================================

    @Test
    void getUltimaSalidaDia_deberiaDevolverLaUltimaSalida_tipo1o3o7() {
        AcFichajes f1 = fichaje(1L, 1, 2, "14:00");
        AcFichajes f2 = fichaje(2L, 3, 2, "18:30");
        AcFichajes f3 = fichaje(3L, 7, 5, "19:15");
        AcFichajes f4 = fichaje(4L, 0, 2, "08:00");

        AcFichajes result = ReflectionTestUtils.invokeMethod(
                service, "getUltimaSalidaDia", List.of(f1, f2, f3, f4)
        );

        assertNotNull(result);
        assertEquals(3, result.getIdFichaje());
    }

    @Test
    void getUltimaSalidaDia_deberiaDevolverNull_siNoHaySalidas() {
        AcFichajes f1 = fichaje(1L, 0, 2, "08:00");
        AcFichajes f2 = fichaje(2L, 6, 5, "09:00");

        AcFichajes result = ReflectionTestUtils.invokeMethod(
                service, "getUltimaSalidaDia", List.of(f1, f2)
        );

        assertNull(result);
    }

    // =========================================================
    // haCambiadoHora
    // =========================================================
    private boolean invokeHaCambiadoHora(String nuevaHora, AcFichajes existente, java.sql.Date fecha) throws Exception {
        Method method = FichajeOnlineServiceImpl.class.getDeclaredMethod(
                "haCambiadoHora",
                String.class,
                AcFichajes.class,
                java.sql.Date.class
        );
        method.setAccessible(true);
        return (boolean) method.invoke(service, nuevaHora, existente, fecha);
    }

    @Test
    void haCambiadoHora_deberiaDevolverFalse_siExistenteEsNull() throws Exception {
        boolean result = invokeHaCambiadoHora("08:30", null, java.sql.Date.valueOf(fechaSql.toLocalDate()));
        assertFalse(result);
    }

    @Test
    void haCambiadoHora_deberiaDevolverTrue_siExistenteNoEsNull_yNuevaHoraEsNull() throws Exception {
        AcFichajes existente = fichaje(1L, 6, 5, "08:30");

        boolean result = invokeHaCambiadoHora(null, existente, java.sql.Date.valueOf(fechaSql.toLocalDate()));

        assertTrue(result);
    }

    @Test
    void haCambiadoHora_deberiaDevolverTrue_siExistenteNoEsNull_yNuevaHoraEsBlank() throws Exception {
        AcFichajes existente = fichaje(1L, 6, 5, "08:30");

        boolean result = invokeHaCambiadoHora("   ", existente, java.sql.Date.valueOf(fechaSql.toLocalDate()));

        assertTrue(result);
    }

    @Test
    void haCambiadoHora_deberiaDevolverFalse_siLaHoraEsLaMisma() throws Exception {
        AcFichajes existente = fichaje(1L, 6, 5, "08:30");

        boolean result = invokeHaCambiadoHora("08:30", existente, java.sql.Date.valueOf(fechaSql.toLocalDate()));

        assertFalse(result);
    }

    @Test
    void haCambiadoHora_deberiaDevolverTrue_siLaHoraEsDistinta() throws Exception {
        AcFichajes existente = fichaje(1L, 6, 5, "08:30");

        boolean result = invokeHaCambiadoHora("08:45", existente, java.sql.Date.valueOf(fechaSql.toLocalDate()));

        assertTrue(result);
    }

    // =========================================================
    // requiereObservaciones
    // =========================================================

    @Test
    void requiereObservaciones_deberiaDevolverTrue_siCambiaEntrada() {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setHoraEntrada("08:45");
        dto.setHoraSalida("18:00");

        AcFichajes baseEntrada = fichaje(1L, 0, 2, "08:30");
        AcFichajes baseSalida = fichaje(2L, 1, 2, "18:00");

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "requiereObservaciones", dto, fechaSql, baseEntrada, baseSalida
        );

        assertTrue(result);
    }

    @Test
    void requiereObservaciones_deberiaDevolverTrue_siCambiaSalida() {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setHoraEntrada("08:30");
        dto.setHoraSalida("18:15");

        AcFichajes baseEntrada = fichaje(1L, 0, 2, "08:30");
        AcFichajes baseSalida = fichaje(2L, 1, 2, "18:00");

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "requiereObservaciones", dto, fechaSql, baseEntrada, baseSalida
        );

        assertTrue(result);
    }

    @Test
    void requiereObservaciones_deberiaDevolverFalse_siNoCambiaNada() {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setHoraEntrada("08:30");
        dto.setHoraSalida("18:00");

        AcFichajes baseEntrada = fichaje(1L, 0, 2, "08:30");
        AcFichajes baseSalida = fichaje(2L, 1, 2, "18:00");

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "requiereObservaciones", dto, fechaSql, baseEntrada, baseSalida
        );

        assertFalse(result);
    }

    @Test
    void requiereObservaciones_deberiaDevolverFalse_siNoHabiaFichajesPrevios() {
        AcFichajesDTO dto = new AcFichajesDTO();
        dto.setHoraEntrada("08:30");
        dto.setHoraSalida("18:00");

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "requiereObservaciones", dto, fechaSql, null, null
        );

        assertFalse(result);
    }

    // =========================================================
    // combinarFechaYHora
    // =========================================================

    @Test
    void combinarFechaYHora_deberiaCombinarCorrectamenteFechaYHora() {
        java.util.Date result = ReflectionTestUtils.invokeMethod(
                service, "combinarFechaYHora", fechaSql, "08:30"
        );

        assertNotNull(result);

        LocalDateTime ldt = LocalDateTime.ofInstant(result.toInstant(), ZoneId.systemDefault());
        assertEquals(LocalDate.of(2026, 4, 15), ldt.toLocalDate());
        assertEquals(LocalTime.of(8, 30), ldt.toLocalTime().withSecond(0).withNano(0));
    }

    // =========================================================
    // debeGuardarHora
    // =========================================================

    @Test
    void debeGuardarHora_deberiaDevolverFalse_siNuevaHoraEsNull() {
        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "debeGuardarHora", null, null, fechaSql
        );

        assertFalse(result);
    }

    @Test
    void debeGuardarHora_deberiaDevolverFalse_siNuevaHoraEsBlank() {
        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "debeGuardarHora", "   ", null, fechaSql
        );

        assertFalse(result);
    }

    @Test
    void debeGuardarHora_deberiaDevolverTrue_siNoExisteYHayHora() {
        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "debeGuardarHora", "08:30", null, fechaSql
        );

        assertTrue(result);
    }

    @Test
    void debeGuardarHora_deberiaDevolverFalse_siExisteYLaHoraEsLaMisma() {
        AcFichajes existente = fichaje(1L, 6, 5, "08:30");

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "debeGuardarHora", "08:30", existente, fechaSql
        );

        assertFalse(result);
    }

    @Test
    void debeGuardarHora_deberiaDevolverTrue_siExisteYLaHoraEsDistinta() {
        AcFichajes existente = fichaje(1L, 6, 5, "08:30");

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "debeGuardarHora", "08:45", existente, fechaSql
        );

        assertTrue(result);
    }

    // =========================================================
    // haCambiadoHoraRespectoExtremo
    // =========================================================

    @Test
    void haCambiadoHoraRespectoExtremo_deberiaDevolverFalse_siExtremoEsNull() {
        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "haCambiadoHoraRespectoExtremo", "08:30", null
        );

        assertFalse(result);
    }

    @Test
    void haCambiadoHoraRespectoExtremo_deberiaDevolverTrue_siHabiaExtremo_yAhoraHoraNull() {
        AcFichajes extremo = fichajeConSegundos(1L, 0, 2, 8, 30, 15);

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "haCambiadoHoraRespectoExtremo", null, extremo
        );

        assertTrue(result);
    }

    @Test
    void haCambiadoHoraRespectoExtremo_deberiaIgnorarSegundos_yDevolverFalse_siHHmmCoincide() {
        AcFichajes extremo = fichajeConSegundos(1L, 0, 2, 8, 30, 45);

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "haCambiadoHoraRespectoExtremo", "08:30", extremo
        );

        assertFalse(result);
    }

    @Test
    void haCambiadoHoraRespectoExtremo_deberiaDevolverTrue_siHHmmEsDistinto() {
        AcFichajes extremo = fichajeConSegundos(1L, 0, 2, 8, 30, 45);

        Boolean result = ReflectionTestUtils.invokeMethod(
                service, "haCambiadoHoraRespectoExtremo", "08:31", extremo
        );

        assertTrue(result);
    }

    // =========================================================
    // upsertFichajeManualDia - INSERT
    // =========================================================

    @Test
    void upsertFichajeManualDia_deberiaInsertar_siNoExiste() throws Exception {
        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser user = mock(AuthenticatedUser.class);
            when(user.getUid()).thenReturn(999);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(user);

            ReflectionTestUtils.invokeMethod(
                    service,
                    "upsertFichajeManualDia",
                    123,
                    fechaSql,
                    "08:30",
                    "alta manual",
                    6,
                    null
            );

            ArgumentCaptor<AcFichajes> captor = ArgumentCaptor.forClass(AcFichajes.class);
            verify(acFichajesRepository).save(captor.capture());

            AcFichajes guardado = captor.getValue();
            assertEquals(123, guardado.getIdCiaEmpleado());
            assertEquals(5, guardado.getAcTipoProcedencia().getIdProcedencia());
            assertEquals(6, guardado.getAcTipoFichaje().getTipoFichaje());
            assertEquals("alta manual", guardado.getObservaciones());
            assertEquals(999, guardado.getIdCiaUsuarioAlta());
            assertNotNull(guardado.getFechaAltaUsuario());

            LocalDateTime ldt = LocalDateTime.ofInstant(guardado.getHoraFichaje().toInstant(), ZoneId.systemDefault());
            assertEquals(LocalTime.of(8, 30), ldt.toLocalTime().withSecond(0).withNano(0));
        }
    }


    // =========================================================
    // upsertFichajeManualDia - UPDATE
    // =========================================================

    @Test
    void upsertFichajeManualDia_deberiaActualizar_siExiste_yHayObservaciones() throws Exception {
        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser user = mock(AuthenticatedUser.class);
            when(user.getUid()).thenReturn(888);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(user);

            AcFichajes existente = fichaje(1L, 6, 5, "08:00");
            existente.setObservaciones("obs antigua");

            ReflectionTestUtils.invokeMethod(
                    service,
                    "upsertFichajeManualDia",
                    123,
                    fechaSql,
                    "08:45",
                    "obs nueva",
                    6,
                    existente
            );

            verify(acFichajesRepository).save(existente);
            assertEquals("obs nueva", existente.getObservaciones());
            assertEquals(888, existente.getIdCiaUsuarioModi());
            assertNotNull(existente.getFechaModiUsuario());

            LocalDateTime ldt = LocalDateTime.ofInstant(existente.getHoraFichaje().toInstant(), ZoneId.systemDefault());
            assertEquals(LocalTime.of(8, 45), ldt.toLocalTime().withSecond(0).withNano(0));
        }
    }

    @Test
    void upsertFichajeManualDia_deberiaActualizar_sinSobrescribirObservaciones_siVienenBlank() throws Exception {
        try (MockedStatic<SecurityUtils> securityMock = Mockito.mockStatic(SecurityUtils.class)) {
            securityMock.when(SecurityUtils::getCurrentUserLogin).thenReturn("test.user");

            AuthenticatedUser user = mock(AuthenticatedUser.class);
            when(user.getUid()).thenReturn(888);
            securityMock.when(SecurityUtils::getCurrentUser).thenReturn(user);

            AcFichajes existente = fichaje(1L, 6, 5, "08:00");
            existente.setObservaciones("obs antigua");

            ReflectionTestUtils.invokeMethod(
                    service,
                    "upsertFichajeManualDia",
                    123,
                    fechaSql,
                    "08:45",
                    "   ",
                    6,
                    existente
            );

            verify(acFichajesRepository).save(existente);
            assertEquals("obs antigua", existente.getObservaciones());
        }
    }

    // =========================================================
    // guardarEnHistoricoYActualizar
    // =========================================================

    @Test
    void guardarEnHistoricoYActualizar_deberiaGuardarHistorico_yActualizarRegistroActual() {
        AcFichajes existente = fichaje(10L, 0, 2, "08:00");
        existente.setIdCiaEmpleado(123);
        existente.setTarjeta("TARJETA1");
        existente.setObservaciones("obs antigua");

        java.util.Date fechaAlta = new java.util.Date(System.currentTimeMillis() - 100000);
        java.util.Date fechaModi = new java.util.Date(System.currentTimeMillis() - 50000);
        existente.setFechaAltaUsuario(fechaAlta);
        existente.setIdCiaUsuarioAlta(111);
        existente.setFechaModiUsuario(fechaModi);
        existente.setIdCiaUsuarioModi(222);

        java.util.Date nuevaHora = toDate(LocalDate.of(2026, 4, 15), LocalTime.of(8, 45));

        ReflectionTestUtils.invokeMethod(
                service,
                "guardarEnHistoricoYActualizar",
                existente,
                nuevaHora,
                "obs nueva",
                999,
                6
        );

        ArgumentCaptor<AcFichajesH> histCaptor = ArgumentCaptor.forClass(AcFichajesH.class);
        verify(acFichajesHRepository).save(histCaptor.capture());

        AcFichajesH hist = histCaptor.getValue();
        assertEquals(10L, Optional.ofNullable(hist.getIdFichaje()));
        assertEquals(123, hist.getIdCiaEmpleado());
        assertEquals(0, hist.getTipoFichaje());
        assertEquals(2, hist.getIdProcedencia());
        assertEquals("TARJETA1", hist.getTarjeta());
        assertEquals("obs antigua", hist.getObservaciones());
        assertEquals(111, hist.getIdCiaUsuarioAlta());
        assertEquals(222, hist.getIdCiaUsuarioModi());

        verify(acFichajesRepository).save(existente);

        assertEquals(5, existente.getAcTipoProcedencia().getIdProcedencia());
        assertEquals(6, existente.getAcTipoFichaje().getTipoFichaje());
        assertEquals(nuevaHora, existente.getHoraFichaje());
        assertEquals("obs nueva", existente.getObservaciones());
        assertEquals(999, existente.getIdCiaUsuarioModi());
        assertNotNull(existente.getFechaModiUsuario());
    }

    @Test
    void guardarEnHistoricoYActualizar_noDeberiaSobrescribirObservaciones_siNuevaEsBlank() {
        AcFichajes existente = fichaje(10L, 0, 2, "08:00");
        existente.setObservaciones("obs antigua");

        java.util.Date nuevaHora = toDate(LocalDate.of(2026, 4, 15), LocalTime.of(8, 45));

        ReflectionTestUtils.invokeMethod(
                service,
                "guardarEnHistoricoYActualizar",
                existente,
                nuevaHora,
                "   ",
                999,
                7
        );

        verify(acFichajesHRepository).save(any(AcFichajesH.class));
        verify(acFichajesRepository).save(existente);

        assertEquals("obs antigua", existente.getObservaciones());
        assertEquals(7, existente.getAcTipoFichaje().getTipoFichaje());
        assertEquals(5, existente.getAcTipoProcedencia().getIdProcedencia());
    }

    // =========================================================
    // getDescansosManualesSemana
    // =========================================================

    @Test
    void getDescansosManualesSemana_deberiaDelegarEnRepositorio() throws Exception {
        java.sql.Date inicio = java.sql.Date.valueOf("2026-04-13");
        java.sql.Date fin = java.sql.Date.valueOf("2026-04-19");
        Integer idEmpleado = 123;

        List<Object[]> esperado = List.of(
                new Object[]{"2026-04-13", 30},
                new Object[]{"2026-04-14", 45}
        );

        doNothing().when(empleadosService).findEmpleadoByIdCia(idEmpleado);
        when(acHorasTotalesRepository.findDescansosManualesSemana(idEmpleado, inicio, fin))
                .thenReturn(esperado);

        // Si validateDatesParameters es private y no quieres depender de su lógica real,
        // este test asume que las fechas son válidas y deja que se ejecute.
        List<Object[]> result = service.getDescansosManualesSemana(inicio, fin, idEmpleado);

        assertEquals(esperado, result);
        verify(empleadosService).findEmpleadoByIdCia(idEmpleado);
        verify(acHorasTotalesRepository).findDescansosManualesSemana(idEmpleado, inicio, fin);
    }

    @Test
    void getDescansosManualesSemana_deberiaRelanzarIntranetException_siEmpleadosServiceFalla() throws Exception {
        java.sql.Date fechaInicio = java.sql.Date.valueOf("2026-04-14");
        java.sql.Date fechaFin = java.sql.Date.valueOf("2026-04-20");
        Integer idCiaEmpleado = 123;

        IntranetException expected = new IntranetException(ErroresEnum.UNAUTHORIZED);

        doThrow(expected)
                .when(empleadosService)
                .findEmpleadoByIdCia(idCiaEmpleado);

        IntranetException thrown = assertThrows(
                IntranetException.class,
                () -> service.getDescansosManualesSemana(fechaInicio, fechaFin, idCiaEmpleado)
        );

        assertEquals("1001", thrown.getErrorKey());
        assertEquals("Sesión caducada", thrown.getMessage());
        assertEquals("Sesión caducada", thrown.getDefaultMessage());

        verify(empleadosService).findEmpleadoByIdCia(idCiaEmpleado);
        verify(acHorasTotalesRepository, never())
                .findDescansosManualesSemana(any(), any(), any());
    }
    @Test
    void getDescansosManualesSemana_deberiaEnvolverExceptionGenerica_enIntranetException() throws Exception {
        java.sql.Date inicio = java.sql.Date.valueOf("2026-04-13");
        java.sql.Date fin = java.sql.Date.valueOf("2026-04-19");
        Integer idEmpleado = 123;

        doNothing().when(empleadosService).findEmpleadoByIdCia(idEmpleado);
        when(acHorasTotalesRepository.findDescansosManualesSemana(idEmpleado, inicio, fin))
                .thenThrow(new RuntimeException("boom"));

        assertThrows(
                IntranetException.class,
                () -> service.getDescansosManualesSemana(inicio, fin, idEmpleado)
        );
    }


}