package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.service.rss.FeedReaderService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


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
    public void testGetInternalBlogPosts2() {
        /*
        MockSecurityTest.mockSecurity();
        Page<RssPosts> posts=Mockito.mock(Page.class);
        ResponseEntity<Page<RssPosts>> result = null;
        Pageable pageable= PageRequest.of(0, 1);
        try{
            if(pageable.getPageNumber()==0) {
                Mockito.when(feedReaderService.readWithCategory(Mockito.any(), Mockito.anyString())).thenReturn(posts);
            }
            else{
                Mockito.when(feedReaderService.readWithCategory(Mockito.any(), Mockito.anyString(),Mockito.any())).thenReturn(posts);
            }
            result = feedReaderController.getInternalBlogPosts2(pageable, StringUtils.EMPTY);
        } catch (Exception e){
            Assert.fail();
        }
        Assert.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assert.assertTrue(result.getBody().getContent() != null);
         */
    }

    @Test
    public void testGetPublicBlogPosts(){

    }


}