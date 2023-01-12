package es.futurespace.intranet.controller.comunicacion;


import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.mocks.MockSecurityTest;
import es.futurespace.intranet.service.rss.FeedReaderService;
import es.futurespace.intranet.utils.rss.RssPosts;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;


public class FeedReaderControllerTest{

    @InjectMocks
    private FeedReaderController feedReaderController;

    @Mock
    private FeedReaderService feedReaderService;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);
    }

    private RssPosts mockRssPosts() {
        RssPosts rssPosts = new RssPosts();
        return rssPosts;
    }
    @Test
    public void testGetInternalBlogPosts2() {

        MockSecurityTest.mockSecurity();
        //Page<RssPosts> posts = (Page<RssPosts>) PageRequest.of(0,1);
        Page<RssPosts> posts = Mockito.mock(Page.class);
        when(posts.getContent()).thenReturn(Collections.emptyList());
        when(posts.getTotalElements()).thenReturn(0L);
        when(posts.getTotalPages()).thenReturn(1);
        when(posts.getNumber()).thenReturn(0);
        when(posts.getSize()).thenReturn(1);
        ResponseEntity<Page<RssPosts>> result;
        Pageable pageable = Mockito.mock(Pageable.class);
        when(pageable.getPageSize()).thenReturn(1);
        when(pageable.getPageNumber()).thenReturn(0);
        when(pageable.getSort()).thenReturn(Sort.unsorted());

        try{

            when(feedReaderService.readWithCategory(
                    Mockito.any(),
                    Mockito.anyString()
                    )).thenReturn(posts);
            result = feedReaderController.getInternalBlogPosts2(
                    pageable,
                    StringUtils.EMPTY);

            Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
            Assert.assertNotNull(result.getBody().getContent());

        } catch (Exception e){
            Assert.fail();
        }


    }

    @Test
    public void testGetPublicBlogPosts(){
        MockSecurityTest.mockSecurity();
        ResponseEntity<List<RssPosts>> response;
        List<RssPosts> rssPostsList = new ArrayList<>();
        rssPostsList.add(mockRssPosts());

        try {
            when(feedReaderService.readEventosYNoticias(
                    Mockito.any(),
                    Mockito.anyInt()
            )).thenReturn(rssPostsList);
            response = feedReaderController.getPublicBlogPosts();
            Assert.assertEquals(HttpStatus.OK, response.getStatusCode());
        }catch (IntranetException e){
            Assert.fail();
        }

    }


}