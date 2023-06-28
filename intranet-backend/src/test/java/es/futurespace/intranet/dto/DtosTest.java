package es.futurespace.intranet.dto;

import es.futurespace.intranet.dto.calendario.TiposJornadaDatosVacacionesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.FichajesControlAccesoDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.dto.mantenimiento.CompaniaDTO;
import es.futurespace.intranet.dto.mantenimiento.EmpleadoManagerSelectorDTO;
import es.futurespace.intranet.dto.mantenimiento.UbicacionesDTO;
import es.futurespace.intranet.dto.mantenimiento.UnidadesEjecucionDTO;
import es.futurespace.intranet.dto.proyectos.*;
import es.futurespace.intranet.dto.rentabilidad.*;
import es.futurespace.intranet.dto.solicitudes.DiasSobreesfuerzoDTO;
import es.futurespace.intranet.dto.solicitudes.DomicilioDTO;
import es.futurespace.intranet.dto.vacaciones.*;
import es.futurespace.intranet.utils.JavaBeanTester;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.beans.IntrospectionException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
public class DtosTest {

    @Test
    public void calendarioDtosTest() throws IntrospectionException {
        JavaBeanTester.test(TiposJornadaDatosVacacionesDTO.class);
    }

    @Test
    public void fichajesDtosTest() throws IntrospectionException {
        JavaBeanTester.test(AcFichajesHorasTotalesDTO.class);
        JavaBeanTester.test(AcTarjetasDTO.class);
        JavaBeanTester.test(FichajesControlAccesoDTO.class);
        JavaBeanTester.test(TarjetasControlAccesoDTO.class);
    }

    @Test
    public void iaDtosTest() throws IntrospectionException {
        JavaBeanTester.test(ActividadLargoPlazoDTO.class);
        JavaBeanTester.test(ConsultaEstadoDTO.class);
        JavaBeanTester.test(EmpleadoPeriodoDTO.class);
        JavaBeanTester.test(EmpleadosIaDTO.class);
        JavaBeanTester.test(EstadosMesDTO.class);
        JavaBeanTester.test(EstadoValidacionManagerDTO.class);
        JavaBeanTester.test(EstadoValidacionRTDTO.class);
        JavaBeanTester.test(IaImputacionesHorasDTO.class);
        JavaBeanTester.test(IaImputacionesProyectosDTO.class);
        JavaBeanTester.test(IAPorSemanaDTO.class);
        JavaBeanTester.test(IAsPasadasDTO.class);
        JavaBeanTester.test(ImputacionActividadDTO.class);
        JavaBeanTester.test(ImputacionDTO.class);
        JavaBeanTester.test(ImputacionesEmpleadoDTO.class);
        JavaBeanTester.test(ImputacionesEstadoYTotalDTO.class);
        JavaBeanTester.test(ImputacionesSemanalesDTO.class);
        JavaBeanTester.test(ImputacionesMesDTO.class);
        JavaBeanTester.test(ImputacionesProyectoDTO.class);
        JavaBeanTester.test(ImputacionLargoPlazoDTO.class);
        JavaBeanTester.test(InformesProductividadDTO.class);
        JavaBeanTester.test(PeriodoDTO.class);
        JavaBeanTester.test(ProyectoPeriodoDTO.class);
        JavaBeanTester.test(ValidacionIAsHorasDTO.class);
        JavaBeanTester.test(ValidacionIAsPeriodosDTO.class);
        JavaBeanTester.test(ValidacionIAsProyectosDTO.class);
    }

    @Test
    public void constructorImputacionActividadDTOTest() {
        Integer idCiaEmpleado = 0;
        Date fechaInicio = new Date(new java.util.Date().getTime());
        Date fechaFin = new Date(new java.util.Date().getTime());
        Integer idEstado = 0;
        List<ImputacionDTO> imputaciones = new ArrayList<>();
        imputaciones.add(new ImputacionDTO());

        ImputacionActividadDTO imputacionActividadDTO = new ImputacionActividadDTO(idCiaEmpleado,
                fechaInicio, fechaFin, idEstado, imputaciones);

        Assert.assertEquals(imputacionActividadDTO.getIdCiaEmpleado(), idCiaEmpleado);
        Assert.assertEquals(imputacionActividadDTO.getFechaInicio(), fechaInicio);
        Assert.assertEquals(imputacionActividadDTO.getFechaFin(), fechaFin);
        Assert.assertEquals(imputacionActividadDTO.getIdEstado(), idEstado);
        Assert.assertEquals(imputacionActividadDTO.getImputaciones().size(), imputaciones.size());
    }

    @Test
    public void mantenimientoDtosTest() throws IntrospectionException {
        JavaBeanTester.test(CompaniaDTO.class);
        JavaBeanTester.test(EmpleadoManagerSelectorDTO.class);
        JavaBeanTester.test(UbicacionesDTO.class);
        JavaBeanTester.test(UnidadesEjecucionDTO.class);
    }

    @Test
    public void proyectosDtosTest() throws IntrospectionException {
        JavaBeanTester.test(ClienteLimitedDTO.class);
        JavaBeanTester.test(FichaProyectoDTO.class);
        JavaBeanTester.test(GestionProyectosDTO.class);
        JavaBeanTester.test(PanelProyectoDTO.class);
        JavaBeanTester.test(PedidoPanelProyectoDTO.class);
        JavaBeanTester.test(ProyectosDTO.class);
        JavaBeanTester.test(SolicitudListaProyectosDTO.class);
    }

    @Test
    public void rentabilidadDtosTest() throws IntrospectionException {
        JavaBeanTester.test(CalidadDTO.class);
        JavaBeanTester.test(CostePuestosDTO.class);
        JavaBeanTester.test(DistribucionRentabilidadDTO.class);
        JavaBeanTester.test(EjecucionesProyectoDTO.class);
        JavaBeanTester.test(EstadoRentabilidadDTO.class);
        JavaBeanTester.test(MesEjecucionDTO.class);
        JavaBeanTester.test(RentabilidadProyectoDTO.class);
    }

    @Test
    public void solicitudesDtosTest() throws IntrospectionException {
        JavaBeanTester.test(DiasSobreesfuerzoDTO.class);
        JavaBeanTester.test(DomicilioDTO.class);
    }

    @Test
    public void vacacionesDtosTest() throws IntrospectionException {
        JavaBeanTester.test(RespuestaValidacionSolicitudesDTO.class);
        JavaBeanTester.test(SolicitudesVacacionesDTO.class);
        JavaBeanTester.test(VacacionesEmpleadoDTO.class);
        JavaBeanTester.test(VacacionesPasadasDTO.class);
        JavaBeanTester.test(ValidacionesVacacionesConflictoDTO.class);
        JavaBeanTester.test(ValidacionesVacacionesDTO.class);
        JavaBeanTester.test(ValidacionesVacacionesGroupByEmpleadoDTO.class);
    }

    @Test
    public void otrosDtosTest() throws IntrospectionException {
        JavaBeanTester.test(EmpleadoEquipoDTO.class);
        JavaBeanTester.test(EmpleadosDTO.class);
        JavaBeanTester.test(EmpleadosLoginDTO.class);
        JavaBeanTester.test(SelectorProyectosDTO.class);
        JavaBeanTester.test(SelectorUnidadEjecucionDTO.class);
    }
}
