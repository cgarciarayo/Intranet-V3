package es.futurespace.intranet.controller.comunicacion;

import es.futurespace.intranet.service.rss.FeedReaderService;
import es.futurespace.intranet.utils.rss.RssPosts;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.inject.Inject;
import java.util.List;

@RestController
@RequestMapping("/api")
public class FeedReaderController {

    private static final Logger log = LogManager.getLogger(FeedReaderController.class);
    private static final String FEED_INTERNAL = "rss.internal";
    private static final String FEED_RSS_PUBLIC = "rss.public";

    @Inject
    private FeedReaderService feedReaderService;

    @Inject
    private Environment env;


    @GetMapping(value = "/feedreader/getInternalBlogPosts2",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RssPosts>> getInternalBlogPosts2() {
        try {
            return new ResponseEntity<>(feedReaderService.read(env.getProperty(FEED_INTERNAL), 4), HttpStatus.OK);
        } catch(Exception e){
            log.error("Error retrieving internal feeds", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/feedreader/getPublicBlogPosts",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<RssPosts>> getPublicBlogPosts() {
        try {
            return new ResponseEntity<>(feedReaderService.readEventosYNoticias(env.getProperty(FEED_RSS_PUBLIC), 4), HttpStatus.OK);
        } catch(Exception e){
            log.error("Error retrieving public feeds", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
}
