package es.futurespace.intranet.service.mantenimiento;

import es.futurespace.intranet.cache.ApplicationContextHolder;
import es.futurespace.intranet.cache.onstartup.SectoresOnStartupCache;
import es.futurespace.intranet.entity.mantenimiento.CtSectores;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.repository.mantenimiento.SectoresRepository;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, SectoresOnStartupCache.class, AuthoritiesConstants.class})
public class SectoresServiceImplTest {

    private final static String NAME = "nombre";
    private final static String ID_CIA_USER = "idCiaUsuario";
    private final static Integer ID_SECTOTR = 0;

    @Mock
    private SectoresRepository sectoresRepository;

    private ApplicationContextHolder applicationContextHolder;

    @InjectMocks
    private SectoresServiceImpl sectoresService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SectoresOnStartupCache.class);
        ReflectionTestUtils.setField(sectoresService,
                "sectoresRepository",
                sectoresRepository);
    }

    //CREATE
    @Test
    public void givenNullNameWhenCreateSectorThrowException() throws Exception {
        //Given
        CtSectores sector = new CtSectores();
        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresByName(any())).thenReturn(null);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            sectoresService.createSector(sector, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingSectorWhenCreateSectorThrowEx() throws Exception {
        //Given
        CtSectores sector = new CtSectores();
        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        sector.setNombre(NAME);

        when(sectoresOnStartupCache.getSectoresByName(any())).thenReturn(sector);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            sectoresService.createSector(sector, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
    
    @Test
    public void givenNotExistingSectorWhenCreatingSectorThenOk() throws Exception{
        //given
        CtSectores ctSectores = new CtSectores();
        List<CtSectores> ctSectoresList = new ArrayList<>();
        
        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);
        
        ctSectores.setNombre(NAME);
        
        when(sectoresOnStartupCache.getSectoresByName(any())).thenReturn(null);
        when(sectoresRepository.save(ctSectores)).thenReturn(ctSectores);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);
        
        //When
        CtSectores createdSector = sectoresService.createSector(ctSectores, ID_CIA_USER);
        
        //Then
        Assert.assertEquals(ctSectores, createdSector);
    }

    @Test
    public void givenExcededLongNameWhenCreateThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<=50; i++){
            nombre += "A";
        }

        CtSectores sector = new CtSectores();
        sector.setNombre(nombre);
        sector.setIdSector(ID_SECTOTR);

        SectoresOnStartupCache sectoresOnstartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnstartupCache.getSectoresByName(any())).thenReturn(sector);
        when(sectoresRepository.save(sector)).thenReturn(sector);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnstartupCache);

        //When
        Exception exception = null;
        try{
            sectoresService.createSector(sector, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //UPDATE
    @Test
    public void givenNullNameWhenUpdateSectorThrowException(){
        //Given
        CtSectores sector = new CtSectores();
        sector.setIdSector(ID_SECTOTR);
        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresByName(any())).thenReturn(sector);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            sectoresService.updateSector(sector, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenNonExistingSectorWhenUpdateSectorThrowException(){
        //Given
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(ID_SECTOTR);
        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresByName(any())).thenReturn(null);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtSectores updatedSector = sectoresService.updateSector(ctSectores, ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenLongNameWhenUpdateSectorThenThrowException() throws Exception {
        //Given
        String nombre = "";
        for (int i=0; i<=50; i++){
            nombre += "A";
        }

        CtSectores sector = new CtSectores();
        sector.setNombre(nombre);
        sector.setIdSector(ID_SECTOTR);

        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresById(any())).thenReturn(sector);
        when(sectoresRepository.save(sector)).thenReturn(sector);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            sectoresService.createSector(sector, ID_CIA_USER);
        } catch (Exception e){
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingSectorWhenUpdateSectorThenOk() throws Exception {
        //Given
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(1);
        ctSectores.setNombre(NAME);

        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresById(any())).thenReturn(ctSectores);
        when(sectoresRepository.save(ctSectores)).thenReturn(ctSectores);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        CtSectores updatedSector = sectoresService.updateSector(ctSectores, ID_CIA_USER);

        //Then
        Assert.assertEquals(ctSectores, updatedSector);
    }

    //DELETE
    @Test
    public void givenNonExistingSectorWhenDeleteSectorThenThrowException(){
        //Given
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(ID_SECTOTR);

        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresById(ctSectores.getIdSector())).thenReturn(null);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        Exception exception = null;
        try{
            CtSectores deletedSector = sectoresService.bajaSector(ctSectores.getIdSector(), ID_CIA_USER);
        } catch (Exception e) {
            exception = e;
        }

        //Then
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    @Test
    public void givenExistingSectorWhenDeleteSectorThenOk() throws Exception {
        //Given
        CtSectores ctSectores = new CtSectores();
        ctSectores.setIdSector(ID_SECTOTR);

        SectoresOnStartupCache sectoresOnStartupCache = Mockito.mock(SectoresOnStartupCache.class);

        when(sectoresOnStartupCache.getSectoresById(any())).thenReturn(ctSectores);
        when(SectoresOnStartupCache.getInstance()).thenReturn(sectoresOnStartupCache);

        //When
        CtSectores deletedSector = sectoresService.bajaSector(ctSectores.getIdSector(), ID_CIA_USER);

        //Then
        Assert.assertEquals(deletedSector, ctSectores);
    }
}
