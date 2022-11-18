package es.futurespace.intranet.dto;

import es.futurespace.intranet.dto.calendario.TiposJornadaDatosVacacionesDTO;
import es.futurespace.intranet.dto.fichajes.AcFichajesHorasTotalesDTO;
import es.futurespace.intranet.dto.fichajes.AcTarjetasDTO;
import es.futurespace.intranet.dto.fichajes.FichajesControlAccesoDTO;
import es.futurespace.intranet.dto.fichajes.TarjetasControlAccesoDTO;
import es.futurespace.intranet.dto.ia.*;
import es.futurespace.intranet.entity.fichajes.AcTarjetas;
import es.futurespace.intranet.utils.JavaBeanTester;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

import java.beans.IntrospectionException;

@RunWith(PowerMockRunner.class)
public class DtosTest {

    @Test
    public void calendariosDtosTest() throws IntrospectionException {
        JavaBeanTester.test(TiposJornadaDatosVacacionesDTO.class);
    }

    @Test
    public void fichajesDtosTest() throws IntrospectionException {
        JavaBeanTester.test(AcFichajesHorasTotalesDTO.class);
        //JavaBeanTester.test(AcTarjetasDTO.class);
        JavaBeanTester.test(FichajesControlAccesoDTO.class);
        JavaBeanTester.test(TarjetasControlAccesoDTO.class);
    }

    @Test
    public void iaDtosTest() throws IntrospectionException{
        //JavaBeanTester.test(ActividadLargoPlazoDTO.class);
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
        JavaBeanTester.test(ImputacionesEstadoYTotalDTO.class);
        JavaBeanTester.test(ImputacionesMesDTO.class);
        JavaBeanTester.test(ImputacionesProyectoDTO.class);
        JavaBeanTester.test(ImputacionesEmpleadoDTO.class);
        //JavaBeanTester.test(ImputacionLargoPlazoDTO.class);
        JavaBeanTester.test(InformesProductividadDTO.class);
        JavaBeanTester.test(PeriodoDTO.class);
        //JavaBeanTester.test(ProyectoPeriodoDTO.class);
        JavaBeanTester.test(ValidacionIAsHorasDTO.class);
        JavaBeanTester.test(ValidacionIAsPeriodosDTO.class);
        JavaBeanTester.test(ValidacionIAsProyectosDTO.class);


    }

}
