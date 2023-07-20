package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.exception.IntranetException;
import es.futurespace.intranet.service.rss.FeedReaderService;
import es.futurespace.intranet.utils.PaginationUtil;
import es.futurespace.intranet.utils.SecurityUtils;
import es.futurespace.intranet.utils.ValidationUtils;
import es.futurespace.intranet.utils.constants.ApiConstants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.rss.RssPosts;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.FEEDREADERCONTROLLER_PATH)
@Log4j2
public class FeedReaderController {

    private static final String FEED_RSS_PUBLIC = "rss.public";
    private static final String FEED_INTERNAL_CATEGORY = "rss.internal.parametro";


    private FeedReaderService feedReaderService;

    private Environment env;

    @Inject
    public FeedReaderController(FeedReaderService feedReaderService,Environment env){
        this.feedReaderService=feedReaderService;
        this.env=env;
    }
    @GetMapping(value = ApiConstants.FEEDREADERCONTROLLER_OBTENERPOSTSINTERNOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<RssPosts>> getInternalBlogPosts2(Pageable pageable,
                                                                @RequestParam(value = "category", required = false) String category) throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            Page<RssPosts> posts;
            if (pageable.getPageNumber() == 0) {
                posts = feedReaderService.readWithCategory(env.getProperty(FEED_INTERNAL_CATEGORY), category);
            } else {
                posts = feedReaderService.readWithCategory(env.getProperty(FEED_INTERNAL_CATEGORY), category, pageable);
            }
            return new ResponseEntity<>(posts,
                    PaginationUtil.generatePaginationHttpHeaders(posts, "/api/feedreader/getInternalBlogPosts2"),
                    HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(FeedReaderController.class);
        }
    }

    @GetMapping(value = ApiConstants.FEEDREADERCONTROLLER_OBTENERPOSTSPUBLICOS_PATH,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RssPosts>> getPublicBlogPosts() throws IntranetException {
        String userLoggedIn = SecurityUtils.getCurrentUserLogin();
        ValidationUtils.comprobarLoginUsuario(userLoggedIn);
        try {
            return new ResponseEntity<>(feedReaderService.readEventosYNoticias(env.getProperty(FEED_RSS_PUBLIC), 4), HttpStatus.OK);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_RESPONSE, userLoggedIn, e.getClass().getSimpleName(), e.getMessage());
            throw new IntranetException(FeedReaderController.class);
        }

    }
}
