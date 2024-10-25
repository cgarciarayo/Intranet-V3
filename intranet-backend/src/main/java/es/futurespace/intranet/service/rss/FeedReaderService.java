package es.futurespace.intranet.service.rss;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import es.futurespace.intranet.utils.constants.Constants;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.rss.RssPosts;
import lombok.extern.log4j.Log4j2;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.jsoup.Jsoup;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.inject.Inject;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.security.cert.X509Certificate;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Log4j2
public class FeedReaderService {

    private static final Pattern patternImg = Pattern.compile("src=\"(http(s)?://.*?.futurespace.es.*?/.*?)\"");
    private static final Pattern PATTERN_IMG_SIZE = Pattern.compile("size-full");
    private static final Pattern PATTERN_P_IMG = Pattern.compile("<p>.*?<img");
    private static final Pattern PATTERN_FIGURE_IMG = Pattern.compile("<figure.*?<img");
    private static final Pattern patternImgBlog = Pattern.compile(".*?content=\"(http(s)?://.*?.futurespace.es.*?/.*?)\"");
    private static final Pattern patternImgBlog2 = Pattern.compile(".*?https?:/(?:/[^/]+)+\\.(?:jpg|gif|png)");

    @Inject
    private Environment env;

    /**
     * Método que se utiliza para leer las publicaciones de los distintos blogs de Future y utilizarlos
     * para formar la Home
     *
     * @param url      - Url de donde se quieren obtener los posts
     * @param numPosts - Número de posts a extraer
     * @return Devuelve una lista de Posts
     */
    public List<RssPosts> read(String url, int numPosts) {

        List<RssPosts> posts = new ArrayList<>();
        String decodedDescription;
        RssPosts rssPost;

        try {
            CloseableHttpResponse response = makeSecureRequest(url);
            InputStream stream = null;

            if (response != null) {
                stream = response.getEntity().getContent();
            }
            SyndFeedInput input = new SyndFeedInput();

            SyndFeed syndFeed = input.build(new XmlReader(stream));
            for (int i = 0; i < numPosts; ++i) {
                if (syndFeed.getEntries().size() > i) {
                    log.debug(Constants.MOSTRANDOARTICULOS, syndFeed.getEntries().get(i).getTitle());
                    rssPost = new RssPosts();
                    rssPost.setTitle(syndFeed.getEntries().get(i).getTitle());
                    rssPost.setAuthor(syndFeed.getEntries().get(i).getAuthor());

                    String decodedCategory = syndFeed.getEntries().get(i).getCategories().get(0).getName();

                    rssPost.setCategory(decodedCategory);
                    rssPost.setLink(syndFeed.getEntries().get(i).getLink());
                    decodedDescription = Jsoup.parse(syndFeed.getEntries().get(i).getDescription().getValue()).text();
                    rssPost.setDesc(decodedDescription);

                    if (syndFeed.getEntries().get(i).getContents().isEmpty()) {
                        if (url.equals(env.getProperty("rss.public"))) {
                            rssPost.setImg(filtradoImgBlog(new URL(syndFeed.getEntries().get(i).getLink())));
                        } else {
                            rssPost.setImg(filtradoImgNoContent(new URL(syndFeed.getEntries().get(i).getUri())));
                        }
                    } else {
                        rssPost.setImg(getImgFromContent(syndFeed.getEntries().get(i).getContents().get(0).getValue()));
                    }

                    rssPost.setDate(new Date((syndFeed.getEntries().get(i).getPublishedDate()).getTime()));
                    posts.add(rssPost);
                }
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_READING_POST_ERROR, e);
        }
        return posts;
    }

    /**
     * Método que se utiliza para leer las publicaciones de los distintos blogs de Future según categoría y utilizarlos
     * para formar la Home
     *
     * @param url      - Url de donde se quieren obtener los posts
     * @param category - Categoría de los posts a extraer
     * @return Devuelve una lista de Posts
     */
    public Page<RssPosts> readWithCategory(String url, String category) {

        log.info(Constants.NOPAGINATION);

        List<RssPosts> posts = new ArrayList<>();
        String decodedDescription;
        RssPosts rssPost;

        List<SyndEntry> entries;
        SyndEntry entry;
        String urlFinal;
        if (category == null || category.equals("")) {
            urlFinal = url + "feed/";
        } else {
            urlFinal = url + "category/" + category + "/feed/";
        }

        try {
            CloseableHttpResponse response = makeSecureRequest(urlFinal);
            InputStream stream = null;
            if (response != null) {

                //LOGS:
                log.info("readWithCategory2: URL FINAL: " +urlFinal);
                log.info("readWithCategory2: STATUS " +response.getStatusLine().getStatusCode());

                stream = response.getEntity().getContent();
            }
            else
            {
                log.info("readWithCategory2: RESPONSE NULL:");
            }
            SyndFeedInput input = new SyndFeedInput();
            SyndFeed syndFeed = input.build(new XmlReader(stream));

            entries = syndFeed.getEntries();
            for (int i = 0; i < 4; i++) {

                entry = entries.get(i);
                log.debug(Constants.MOSTRANDOARTICULOS, entry.getTitle());

                rssPost = new RssPosts();
                rssPost.setTitle(entry.getTitle());
                rssPost.setAuthor(entry.getAuthor());

                String decodedCategory = entry.getCategories().get(0).getName();
                rssPost.setCategory(decodedCategory);
                rssPost.setLink(entry.getLink());
                decodedDescription = Jsoup.parse(entry.getDescription().getValue()).text();
                rssPost.setDesc(decodedDescription);

                if (syndFeed.getEntries().get(i).getContents().isEmpty()) {
                    if (url.equals(env.getProperty("rss.public"))) {
                        rssPost.setImg(filtradoImgBlog(new URL(entry.getLink())));
                    } else {
                        rssPost.setImg(filtradoImgNoContent(new URL(entry.getUri())));
                    }
                } else {
                    rssPost.setImg(getImgFromContent(entry.getContents().get(0).getValue()));
                }

                rssPost.setDate(new Date((entry.getPublishedDate()).getTime()));
                posts.add(rssPost);
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_READING_POST_ERROR, e);
        }

        return new PageImpl<>(posts, PageRequest.of(1, 4), 4);
    }


    /**
     * Método que se utiliza para leer las publicaciones de los distintos blogs de Future según categoría y utilizarlos
     * para formar la Home
     *
     * @param url      - Url de donde se quieren obtener los posts
     * @param category - Categoría de los posts a extraer
     * @param pageable - Pageable recibido de front
     * @return Devuelve una lista de Posts
     */
    public Page<RssPosts> readWithCategory(String url, String category, Pageable pageable) {

        log.info(Constants.PAGINATION);

        List<RssPosts> posts = new ArrayList<>();
        String decodedDescription;
        RssPosts rssPost;

        if (pageable == null) {
            pageable = PageRequest.of(1, 4);
        }

        int nPosts = 0;
        int i = (int) Math.ceil((double) (pageable.getPageSize() * pageable.getPageNumber()) / 10);
        log.debug(i);
        int totalEntries = (i - 1) * 10;
        int nEntries = 10;
        List<SyndEntry> entries;
        SyndEntry entry;
        String urlFinal;
        if (category == null || category.equals("")) {
            urlFinal = url + "feed/";
        } else {
            urlFinal = url + "category/" + category + "/feed/";
        }
        try {
            CloseableHttpResponse response;
            while (nEntries == 10) {
                log.debug(urlFinal + "?paged=" + i);
                response = makeSecureRequest(urlFinal + "?paged=" + i);
                InputStream stream = null;
                if (response != null) {

                    //LOGS:
                    log.info("readWithCategory3: URL FINAL: " +urlFinal + "?paged=" + i);
                    log.info("readWithCategory3: STATUS " +response.getStatusLine().getStatusCode());

                    stream = response.getEntity().getContent();
                }

                else
                {
                    log.info("readWithCategory3: RESPONSE NULL:");
                }
                SyndFeedInput input = new SyndFeedInput();
                SyndFeed syndFeed = input.build(new XmlReader(stream));

                entries = syndFeed.getEntries();
                nEntries = entries.size();
                totalEntries += nEntries;

                log.debug(nEntries);
                log.debug(totalEntries);
                if (nPosts < 4) {
                    for (nPosts = 0; nPosts < pageable.getPageSize(); nPosts++) {

                        entry = entries.get(nPosts);
                        log.debug(Constants.MOSTRANDOARTICULOS, entry.getTitle());

                        rssPost = new RssPosts();
                        rssPost.setTitle(entry.getTitle());
                        rssPost.setAuthor(entry.getAuthor());

                        String decodedCategory = entry.getCategories().get(0).getName();
                        rssPost.setCategory(decodedCategory);
                        rssPost.setLink(entry.getLink());
                        decodedDescription = Jsoup.parse(entry.getDescription().getValue()).text();
                        rssPost.setDesc(decodedDescription);

                        if (syndFeed.getEntries().get(nPosts).getContents().isEmpty()) {
                            if (url.equals(env.getProperty("rss.public"))) {
                                rssPost.setImg(filtradoImgBlog(new URL(entry.getLink())));
                            } else {
                                rssPost.setImg(filtradoImgNoContent(new URL(entry.getUri())));
                            }
                        } else {
                            rssPost.setImg(getImgFromContent(entry.getContents().get(0).getValue()));
                        }

                        rssPost.setDate(new Date((entry.getPublishedDate()).getTime()));
                        posts.add(rssPost);
                    }
                }
                i++;
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_READING_POST_ERROR, e);
        }
        log.debug(totalEntries);
        return new PageImpl<>(posts, pageable, totalEntries);
    }

    /**
     * Método que se utiliza para leer las publicaciones de los distintos blogs de Future y utilizarlos
     * para formar la Home
     *
     * @param url      - Url de donde se quieren obtener los posts
     * @param numPosts - Número de posts a extraer
     * @return Devuelve una lista de Posts
     */
    public List<RssPosts> readEventosYNoticias(String url, int numPosts) {

        List<RssPosts> posts = new ArrayList<>();
        String decodedDescription;
        RssPosts rssPost;

        try {
            int nPost = 0;
            int page = 1;
            while (nPost < numPosts) {
                CloseableHttpResponse response = makeSecureRequest(url + "?paged=" + page);
                InputStream stream = null;

                if (response != null) {

                    //LOGS:
                    log.info("readEventosYNoticias: URL FINAL: " +url + "?paged=" + page);
                    log.info("readEventosYNoticias: STATUS " +response.getStatusLine().getStatusCode());

                    stream = response.getEntity().getContent();
                }
                else
                {
                    log.info("readEventosYNoticias: RESPONSE NULL:");
                }
                SyndFeedInput input = new SyndFeedInput();

                int i = 0;
                SyndFeed syndFeed = input.build(new XmlReader(stream));
                while (syndFeed.getEntries().size() > i && nPost < numPosts) {
                    String decodedCategory = syndFeed.getEntries().get(i).getCategories().get(0).getName();
                    if (!decodedCategory.equals("Eventos y Noticias")) {
                        i++;
                        continue;
                    }
                    log.debug(Constants.MOSTRANDOARTICULOS, syndFeed.getEntries().get(i).getTitle());
                    rssPost = new RssPosts();
                    rssPost.setTitle(syndFeed.getEntries().get(i).getTitle());
                    rssPost.setAuthor(syndFeed.getEntries().get(i).getAuthor());

                    rssPost.setCategory(decodedCategory);
                    rssPost.setLink(syndFeed.getEntries().get(i).getLink());
                    decodedDescription = Jsoup.parse(syndFeed.getEntries().get(i).getDescription().getValue()).text();
                    rssPost.setDesc(decodedDescription);

                    if (syndFeed.getEntries().get(i).getContents().isEmpty()) {
                        if (url.equals(env.getProperty("rss.public"))) {
                            rssPost.setImg(filtradoImgBlog(new URL(syndFeed.getEntries().get(i).getLink())));
                        } else {
                            rssPost.setImg(filtradoImgNoContent(new URL(syndFeed.getEntries().get(i).getUri())));
                        }
                    } else {
                        rssPost.setImg(getImgFromContent(syndFeed.getEntries().get(i).getContents().get(0).getValue()));
                    }

                    rssPost.setDate(new Date((syndFeed.getEntries().get(i).getPublishedDate()).getTime()));
                    posts.add(rssPost);
                    nPost++;
                    i++;
                }
                page++;
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_READING_POST_ERROR, e);
        }

        return posts;
    }

    /**
     * Método utilizado para extraer las imágenes que se ven en cada uno de los posts
     *
     * @param uri - Uri de la página donde esta contenida la imagen (el post en si)
     * @return String con la url de la imagen
     */
    private String filtradoImgBlog(URL uri) {

        String line = "";
        try {
            CloseableHttpResponse response = makeSecureRequest(uri.toString());
            HttpEntity httpEntity;
            InputStream inputStream = null;

            if (response != null) {
                httpEntity = response.getEntity();
                inputStream = httpEntity.getContent();
            }
            assert inputStream != null;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader br = new BufferedReader(inputStreamReader);

            while ((line = br.readLine()) != null) {
                if (patternImgBlog.matcher(line).find() && patternImgBlog2.matcher(line).find()) {
                    return getImgFromContentBlog(line);
                }
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_EXTRACTING_ERROR, e);
        }

        return line;
    }

    /**
     * Método que extrae el patron indicado de un string
     *
     * @param content - array de caracteres
     * @return Devuelve el string que cumple el patron (regex)
     */
    private String getImgFromContentBlog(String content) {
        Matcher m = patternImgBlog.matcher(content);
        if (m.find() && m.groupCount() >= 1) {
            return m.group(1);
        }
        return "";
    }

    /**
     * Metodo utilizado para extraer las imagenes que se ven en cada uno de los posts de la seccion del blog de la home
     *
     * @param uri - Uri de la pagina donde esta contenida la imagen (el post en si)
     * @return String con la url de la imagen
     */
    private String filtradoImgNoContent(URL uri) {
        String line = "";
        try {
            CloseableHttpResponse response = makeSecureRequest(uri.toString());
            HttpEntity httpEntity;
            InputStream inputStream = null;
            if (response != null) {
                httpEntity = response.getEntity();
                inputStream = httpEntity.getContent();
            }
            assert inputStream != null;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            BufferedReader br = new BufferedReader(inputStreamReader);

            while ((line = br.readLine()) != null) {
                if (PATTERN_IMG_SIZE.matcher(line).find() || PATTERN_P_IMG.matcher(line).find() || PATTERN_FIGURE_IMG.matcher(line).find()) {
                    return getImgFromContent(line);
                }
            }
        } catch (Exception e) {
            log.error(LogConstants.LOG_GETTING_ERROR, e);
        }

        return line;
    }

    /**
     * Metodo que extrae el patron indicado de un string
     *
     * @param content - array de caracteres
     * @return Devuelve el string que cumple el patron (regex)
     */
    private String getImgFromContent(String content) {
        Matcher m = patternImg.matcher(content);
        if (m.find() && m.groupCount() >= 1) {
            return m.group(1);
        }
        return "";
    }


    /**
     * Este metodo se utiliza para realiza una peticion a una web externa y extraer informacion de forma segura.
     * Se utiliza un protocolo de seguridad para que la pagina no rechace las peticiones (TLS 1.2)
     *
     * @param url - URL donde se quiere hacer la peticion
     * @return CloseableHttpResponse - Respuesta del sitio web
     */
    private CloseableHttpResponse makeSecureRequest(String url) {
        CloseableHttpResponse response = null;
        try {
            SSLContext sslContext;
            sslContext = SSLContext.getInstance("TLSv1.2");
            sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                public void checkClientTrusted(X509Certificate[] x509Certificates, String s) {
                    // Not needed
                }

                public void checkServerTrusted(X509Certificate[] x509Certificates, String s) {
                    // Not needed
                }

                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }

            }}, new java.security.SecureRandom());

            SSLConnectionSocketFactory sslsf = new SSLConnectionSocketFactory(sslContext);
            CloseableHttpClient client = HttpClients.custom().setSSLSocketFactory(sslsf).build();
            HttpUriRequest request = new HttpGet(url);
            response = client.execute(request);
        } catch (Exception e) {
            log.error(LogConstants.LOG_ERROR_PETICION, e);
        }

        return response;
    }
}
