package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.rss.FeedReaderService;
import es.futurespace.intranet.utils.rss.RssPosts;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;


public class FeedReaderControllerTest{

    @InjectMocks
    FeedReaderController feedReaderController;

    @Mock
    FeedReaderService feedReaderService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    @Test
    @Ignore
    public void testGetInternalBlogPosts2() {

        MockSecurityTest.mockSecurity();
        Page<RssPosts> posts= Mockito.mock(Page.class);
        ResponseEntity<Page<RssPosts>> result = null;
        Pageable pageable = PageRequest.of(0, 1);
        try{

            Mockito.when(feedReaderService.readWithCategory(
                    Mockito.any(), Mockito.anyString()))
                    .thenReturn(posts);
            result = feedReaderController.getInternalBlogPosts2(pageable, StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
            Assert.assertNotNull(result.getBody().getContent());

            pageable = PageRequest.of(1, 1);
            Mockito.when(feedReaderService.readWithCategory(Mockito.any(), Mockito.anyString(), Mockito.any(Pageable.class))).thenReturn(posts);
            result = feedReaderController.getInternalBlogPosts2(pageable, StringUtils.EMPTY);
            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
            Assert.assertNotNull(result.getBody().getContent());

        } catch (Exception e){
            Assert.fail();
        }


    }

    @Test
    @Ignore
    public void testGetPublicBlogPosts(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<RssPosts>> response = null;
        List<RssPosts> rssPostsList = new ArrayList<>();

        Mockito.when(feedReaderService.readEventosYNoticias(
                Mockito.any(),
                Mockito.anyInt()
        )).thenReturn(rssPostsList);

        response = feedReaderController.getPublicBlogPosts();

        Assert.assertEquals(HttpStatus.OK, response.getStatusCode());

    }


}