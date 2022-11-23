package es.futurespace.intranet.email.templates;

import es.futurespace.intranet.cache.onstartup.PuestosOnStartupCache;
import es.futurespace.intranet.email.templates.tags.MailTagBuilder;
import es.futurespace.intranet.entity.mantenimiento.EmEmpleados;
import es.futurespace.intranet.security.SecurityUtils;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class MailTemplateLoader {
    private static final EmEmpleados empleadoConectado = SecurityUtils.getCurrentUser();
    //protected static final Log log = LogFactory.getLog(this.getClass());
    private static final Logger log = FsLogManager.getLogger(PuestosOnStartupCache.class);
    //private static final Logger log = WebLogManager.getLog();

    private static final String RESOURCE_FOLDER = "mailtemplates";
    private static final String HTML_EXTENSION = ".html";
    private static final String TXT_EXTENSION = "_SUBJECT.txt";


    public static MailBean generateBody(String trId, MailTagBuilder mailTagBuilder) {
        String preSubject = loadSubject(trId, mailTagBuilder.getHTML_FILE_ENUM());
        log.debug("[{}] preSubject = [{}]", trId, preSubject);
        String transformedSubject = mailTagBuilder.replaceTags(preSubject);
        log.debug("[{}] transformedSubject = [{}]", trId, transformedSubject);
        String preBody = loadHtmlBody(trId, mailTagBuilder.getHTML_FILE_ENUM());
        log.debug("[{}] preBody = [{}]", trId, preBody);
        String transformedBody = mailTagBuilder.replaceTags(preBody);
        log.debug("[{}] transformedBody = [{}]", trId, transformedBody);
        return new MailBean(transformedBody, transformedSubject);
    }


    private static String loadHtmlBody(String trId, HtmlFileEnum htmlFileEnum) {
        ClassLoader classLoader = MailTemplateLoader.class.getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(RESOURCE_FOLDER +
                File.separator + htmlFileEnum.name() + HTML_EXTENSION);
        String body = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));
        log.debug("[{}] body found:\n{}", trId, body);
        return body;
    }

    private static String loadSubject(String trId, HtmlFileEnum htmlFileEnum) {
        ClassLoader classLoader = MailTemplateLoader.class.getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(RESOURCE_FOLDER +
                File.separator + htmlFileEnum.name() + TXT_EXTENSION);
        String body = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));
        log.debug("[{}] body found:\n{}", trId, body);
        return body;
    }

}
