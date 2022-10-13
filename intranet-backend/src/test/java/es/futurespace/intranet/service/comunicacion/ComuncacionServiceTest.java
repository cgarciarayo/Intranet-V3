package es.futurespace.intranet.service.comunicacion;

import es.futurespace.intranet.entity.comunicacion.CmDocumentos;
import es.futurespace.intranet.entity.comunicacion.CmVideos;
import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.AuthoritiesConstants;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.sql.Date;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"javax.management.*"})
@PrepareForTest({SecurityUtils.class, CmDocumentos.class, AuthoritiesConstants.class})
public class ComuncacionServiceTest {

    private static final Date FECHA_PUBLICACION = new Date(System.currentTimeMillis());
    private static final String NOMBRE ="nombre";
    private static final Integer ID_OFICINA = 0;
    private static final String URL = "url";
    private static final String DESCRIPCION = "descripción";
    private static final String USER_LOGGED_IN = "userLoggedIn";
    private static final Integer USER_ID_CIA = 0;


    @InjectMocks
    private ComunicacionServiceImpl comunicacionService;


    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    /////////////////////////////////////////////// Documentos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    //Create
    @Test
    public void givenNullNameWhenCreateOrUpdateDocumentThrowException() {
        //Given
        CmDocumentos documento = new CmDocumentos();

        documento.setNombre(null);
        documento.setIdOficina(ID_OFICINA);
        documento.setFechaPublicacion(FECHA_PUBLICACION);
        documento.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.newDocument(documento,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNullIdOfficeWhenCreateOrUpdateDocumentThrowException() {
        //Given
        CmDocumentos documento = new CmDocumentos();

        documento.setNombre(NOMBRE);
        documento.setIdOficina(null);
        documento.setFechaPublicacion(FECHA_PUBLICACION);
        documento.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.newDocument(documento,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNullPublicationDateWhenCreateOrUpdateDocumentThrowException() {
        //Given
        CmDocumentos documento = new CmDocumentos();

        documento.setNombre(NOMBRE);
        documento.setIdOficina(ID_OFICINA);
        documento.setFechaPublicacion(null);
        documento.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.newDocument(documento,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNullUrlWhenCreateOrUpdateDocumentThrowException() {
        //Given
        CmDocumentos documento = new CmDocumentos();

        documento.setNombre(NOMBRE);
        documento.setIdOficina(ID_OFICINA);
        documento.setFechaPublicacion(FECHA_PUBLICACION);
        documento.setUrl(null);

        //When
        Exception exception = null;
        try{
            comunicacionService.newDocument(documento,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNotFoundDocumentWhenUpdateDocumentThrowException() {
        //Given
        CmDocumentos documento = new CmDocumentos();

        documento.setIdDocumento(0);
        documento.setNombre(NOMBRE);
        documento.setIdOficina(ID_OFICINA);
        documento.setFechaPublicacion(FECHA_PUBLICACION);
        documento.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.updateDocument(documento,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNulIDDocumentWhenDeleteDocumentThrowException() {
        //Given
        Integer idDocumento = null;

        //When
        Exception exception = null;
        try{
            comunicacionService.deleteDocument(idDocumento,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNotFoundDocumentWhenDeleteDocumentThrowException() {
        //Given
        Integer idDocumento = 0;

        //When
        Exception exception = null;
        try{
            comunicacionService.deleteDocument(idDocumento, USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    ///////////////////////////////////////////////// Vídeos \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\

    //Create
    @Test
    public void givenNullNameWhenCreateOrUpdateVideoThrowException() {
        //Given
        CmVideos video = new CmVideos();

        video.setNombre(null);
        video.setDescripcion(DESCRIPCION);
        video.setFechaPublicacion(FECHA_PUBLICACION);
        video.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.newVideo(video,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNullDescriptionWhenCreateOrUpdateDocumentThrowException() {
        //Given
        CmVideos video = new CmVideos();

        video.setNombre(NOMBRE);
        video.setDescripcion(null);
        video.setFechaPublicacion(FECHA_PUBLICACION);
        video.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.newVideo(video,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNullPublicationDateWhenCreateOrUpdateVideoThrowException() {
        //Given
        CmVideos video = new CmVideos();

        video.setNombre(NOMBRE);
        video.setDescripcion(DESCRIPCION);
        video.setFechaPublicacion(null);
        video.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.newVideo(video,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNullUrlWhenCreateOrUpdateVideoThrowException() {
        //Given
        CmVideos video = new CmVideos();

        video.setNombre(NOMBRE);
        video.setDescripcion(DESCRIPCION);
        video.setFechaPublicacion(FECHA_PUBLICACION);
        video.setUrl(null);

        //When
        Exception exception = null;
        try{
            comunicacionService.updateVideo(video,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNotFoundVideoWhenUpdateVideoThrowException() {
        //Given
        CmVideos video = new CmVideos();

        video.setIdVideo(0);
        video.setNombre(NOMBRE);
        video.setDescripcion(DESCRIPCION);
        video.setFechaPublicacion(FECHA_PUBLICACION);
        video.setUrl(URL);

        //When
        Exception exception = null;
        try{
            comunicacionService.updateVideo(video,USER_ID_CIA,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNulIdVideoWhenDeleteVideoThrowException() {
        //Given
        Integer idVideo = null;

        //When
        Exception exception = null;
        try{
            comunicacionService.deleteVideo(idVideo,USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }

    //Create
    @Test
    public void givenNotFoundVideoWhenDeleteVideoThrowException() {
        //Given
        Integer idVideo = 0;

        //When
        Exception exception = null;
        try{
            comunicacionService.deleteVideo(idVideo, USER_LOGGED_IN);
        } catch (Exception e){
            exception = e;
        }

        //Then
        assert exception != null;
        Assert.assertEquals(IntranetException.class, exception.getClass());
    }
}
