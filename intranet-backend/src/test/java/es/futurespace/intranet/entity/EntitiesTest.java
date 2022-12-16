package es.futurespace.intranet.entity;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.fichajes.*;
import es.futurespace.intranet.entity.ia.CtEstadosImputaciones;
import es.futurespace.intranet.entity.ia.IaImputacionesHoras;
import es.futurespace.intranet.entity.ia.IaImputacionesProyectos;
import es.futurespace.intranet.entity.ia.IaPeriodoImputaciones;
//import es.futurespace.intranet.entity.iamigracion.*;
import es.futurespace.intranet.entity.mantenimiento.*;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendarios;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaCalendariosVacaciones;
import es.futurespace.intranet.entity.mantenimiento.calendario.CaTiposJornadas;
import es.futurespace.intranet.entity.mantenimiento.calendario.CtTiposDia;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtPaises;
import es.futurespace.intranet.entity.mantenimiento.clientes.CtProvincias;
import es.futurespace.intranet.entity.oficinas.CtOficinas;
import es.futurespace.intranet.entity.proyectos.*;
import es.futurespace.intranet.entity.rentabilidad.RtEjecuciones;
import es.futurespace.intranet.entity.rentabilidad.RtEstadosRentabilidad;
import es.futurespace.intranet.entity.security.AccountCredentials;
import es.futurespace.intranet.entity.security.CurrentUser;
import es.futurespace.intranet.entity.solicitudes.CtEstadosSolicitud;
import es.futurespace.intranet.entity.solicitudes.EmDiasSobreesfuerzo;
import es.futurespace.intranet.entity.vacaciones.CtEstadosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcPeriodosVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacaciones;
import es.futurespace.intranet.entity.vacaciones.VcSolicitudesVacacionesProyecto;
import es.futurespace.intranet.utils.JavaBeanTester;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.beans.IntrospectionException;

/**
 * Clase de test de entidades
 */
@RunWith(PowerMockRunner.class)
public class EntitiesTest {

    /**
     * Test comunicacion entities.
     *
     * @throws IntrospectionException the introspection exception
     */
    @Test
    public void testComunicacionEntities() throws IntrospectionException {
        JavaBeanTester.test(CmDocumentos.class);
        JavaBeanTester.test(CmVideos.class);
        JavaBeanTester.test(CtTiposVideo.class);
    }

    /**
     * Test fichajes entities.
     *
     * @throws IntrospectionException the introspection exception
     */
    @Test
    public void testFichajesEntities() throws IntrospectionException {
        JavaBeanTester.test(AcFichajes.class);
        JavaBeanTester.test(AcFichajesErroneos.class);
        JavaBeanTester.test(AcFichajesExternos.class);
        JavaBeanTester.test(AcFichajesExternosHorasTotales.class);
        JavaBeanTester.test(AcFichajesHorasTotales.class);
        JavaBeanTester.test(AcMantenimientoFichajes.class);
        JavaBeanTester.test(AcTarjetas.class);
        JavaBeanTester.test(AcTipoFichaje.class);
        JavaBeanTester.test(AcTipoProcedencia.class);
        JavaBeanTester.test(AcUsuariosExternos.class);
        JavaBeanTester.test(EmDatosSesion.class);
    }

    @Test
    public void testIaEntities() throws IntrospectionException {
        JavaBeanTester.test(CtEstadosImputaciones.class);
        JavaBeanTester.test(IaImputacionesHoras.class);
        JavaBeanTester.test(IaImputacionesProyectos.class);
        JavaBeanTester.test(IaPeriodoImputaciones.class);
    }

    /*
    @Test
    public void testIaMigracionEntities() throws IntrospectionException {
        JavaBeanTester.test(EmImputacionesHoras.class);
        JavaBeanTester.test(EmPeriodoImputaciones.class);
        JavaBeanTester.test(EmProyectosImputados.class);
        JavaBeanTester.test(ImputacionesHorasFK.class);
        JavaBeanTester.test(PeriodoImputacionesPK.class);
        JavaBeanTester.test(ProyectosImputadosPK.class);
    }
     */

    @Test
    public void testMantenimientoCalendarioEntities() throws IntrospectionException {
        JavaBeanTester.test(CaCalendarios.class);
        JavaBeanTester.test(CaCalendariosVacaciones.class);
        JavaBeanTester.test(CaTiposJornadas.class);
        JavaBeanTester.test(CtTiposDia.class);
    }

    @Test
    public void testMantenimientoClientesEntities() throws IntrospectionException {
        JavaBeanTester.test(CtPaises.class);
        JavaBeanTester.test(CtProvincias.class);
    }

    @Test
    public void testMantenimientoEntities() throws IntrospectionException {
        JavaBeanTester.test(AlAlarmas.class);
        JavaBeanTester.test(ClClientes.class);
        JavaBeanTester.test(CoCompania.class);
        JavaBeanTester.test(CtCompromisos.class);
        JavaBeanTester.test(CtContactos.class);
        JavaBeanTester.test(CtEstadosOferta.class);
        JavaBeanTester.test(CtEstadosProyecto.class);
        JavaBeanTester.test(CtProbabilidadesVenta.class);
        JavaBeanTester.test(CtPuestos.class);
        JavaBeanTester.test(CtRoles.class);
        JavaBeanTester.test(CtSectores.class);
        JavaBeanTester.test(CtTipoCalculoRentabilidad.class);
        JavaBeanTester.test(CtTiposActividad.class);
        JavaBeanTester.test(CtTiposCliente.class);
        JavaBeanTester.test(CtTiposDesarrollo.class);
        JavaBeanTester.test(CtTiposDomicilio.class);
        JavaBeanTester.test(CtTiposGestorDocumentacion.class);
        JavaBeanTester.test(CtTiposProyecto.class);
        JavaBeanTester.test(CtUnidadesEjecucion.class);
        JavaBeanTester.test(CtValores.class);
        JavaBeanTester.test(EmDomiciliosEmpleado.class);
        JavaBeanTester.test(EmEmpleados.class);
        JavaBeanTester.test(EmRolesEmpleado.class);
    }

    @Test
    public void testOficinasEntities() throws IntrospectionException {
        JavaBeanTester.test(CtOficinas.class);
    }

    @Test
    public void testProyectosEntities() throws IntrospectionException {
        JavaBeanTester.test(CtTiposGestorDocumental.class);
        JavaBeanTester.test(CtTransicionEstadosProyecto.class);
        JavaBeanTester.test(CtTransicionEstadosProyectoPK.class);
        JavaBeanTester.test(PrEquiposTrabajo.class);
        JavaBeanTester.test(PrOfertas.class);
        JavaBeanTester.test(PrPedidos.class);
        JavaBeanTester.test(PrProyectos.class);
        JavaBeanTester.test(PrValidadores.class);
        JavaBeanTester.test(RtOfertas.class);
        JavaBeanTester.test(RtOfertasPk.class);
    }

    @Test
    public void testRentabilidadEntities() throws IntrospectionException {
        JavaBeanTester.test(RtEjecuciones.class);
        JavaBeanTester.test(RtEstadosRentabilidad.class);
    }

    @Test
    public void testSecurityEntities() throws IntrospectionException {
        JavaBeanTester.test(AccountCredentials.class);
        //JavaBeanTester.test(CurrentUser.class);
    }

    @Test
    public void testSolicitudesEntities() throws IntrospectionException {
        JavaBeanTester.test(CtEstadosSolicitud.class);
        JavaBeanTester.test(EmDiasSobreesfuerzo.class);
    }

    @Test
    public void testVacacionesEntities() throws IntrospectionException {
        JavaBeanTester.test(CtEstadosVacaciones.class);
        JavaBeanTester.test(VcPeriodosVacaciones.class);
        JavaBeanTester.test(VcSolicitudesVacaciones.class);
        JavaBeanTester.test(VcSolicitudesVacacionesProyecto.class);
    }
}
