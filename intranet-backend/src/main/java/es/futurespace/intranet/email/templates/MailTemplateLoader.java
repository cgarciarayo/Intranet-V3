package es.futurespace.intranet.email.templates;

import es.futurespace.intranet.email.templates.tags.MailTagBuilder;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Log4j2
public class MailTemplateLoader {

    private static final String RESOURCE_FOLDER = "mailtemplates";
    private static final String HTML_EXTENSION = ".html";
    private static final String TXT_EXTENSION = "_SUBJECT.txt";

    private MailTemplateLoader() {
    }

    public static MailBean generateBody(String trId, MailTagBuilder mailTagBuilder) {

        /************************************************************************
         * MODIFICACION PARA LEER DE BBDD LOS ASUNTOS DE LOS EMAILS:            *
         * se pasa cómo parámetro "mailTagBuilder" a la función "loadSubject",  *
         * que contiene un mapa con el cuerpo, el asunto y la plantilla html    *
         * de la alarma seleccionada en el formulario.                          *
         ************************************************************************/

        String preSubject = loadSubject(trId, mailTagBuilder/*mailTagBuilder.getHTML_FILE_ENUM()*/);
        log.debug("[{}] preSubject = [{}]", trId, preSubject);
        String transformedSubject = mailTagBuilder.replaceTags(preSubject);
        log.debug("[{}] transformedSubject = [{}]", trId, transformedSubject);
        String preBody = loadHtmlBody(trId, mailTagBuilder.getHTML_FILE_ENUM());
        String transformedBody = mailTagBuilder.replaceTags(preBody);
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
        return body;
    }

    private static String loadSubject(String trId, MailTagBuilder mailTagBuilder/*HtmlFileEnum htmlFileEnum*/) {
        Map<String, String> mapTags = mailTagBuilder.getMap();
        String subjectRaw = mailTagBuilder.getHTML_FILE_ENUM().name();//mapTags.get("%ID_PROYECTO%");
        String[] subjectParts = subjectRaw.split("_");
        String subject="";
        for(String part: subjectParts){
            subject+=part +" ";
        }


        /**********************************************************************
         * MODIFICACION PARA LEER DE BBDD LOS ASUNTOS DE LOS EMAILS:          *
         * al recibir "mailTagBuilder", se recibe el mapa asociado a este,    *
         * por lo que se busca mediante la "key" el asunto contenido          *
         * y se devuelve.                                                     *
         **********************************************************************/

        ClassLoader classLoader = MailTemplateLoader.class.getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(RESOURCE_FOLDER +
                                  File.separator + subject/*htmlFileEnum.name() + TXT_EXTENSION*/);


        /*NOTA: En la variable "InputStream" se añade el asunto del mapa y se quita la plantilla txt que se estaba
         leyendo junto con el código siguiente, que realiza un buffer para leer dicha plantilla.*/

        /*String body = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));
        log.debug("[{}] body found:\n{}", trId, body);*/

        return subject/*body*/;
    }

}
