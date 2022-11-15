package es.futurespace.intranet.entity;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.entity.comunicacion.CtTiposVideo;
import es.futurespace.intranet.entity.fichajes.*;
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

}
