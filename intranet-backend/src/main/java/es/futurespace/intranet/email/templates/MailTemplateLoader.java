//package es.futurespace.intranet.email.templates;
//
//import es.futurespace.intranet.email.templates.tags.MailTagBuilder;
//import es.futurespace.intranet.utils.enums.HtmlFileEnum;
//import lombok.extern.log4j.Log4j2;
//
//import java.io.BufferedReader;
//import java.io.File;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.nio.charset.StandardCharsets;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Log4j2
//public class MailTemplateLoader {
//
//    private static final String RESOURCE_FOLDER = "mailtemplates";
//    private static final String HTML_EXTENSION = ".html";
//
//    private MailTemplateLoader() {
//    }
//
//    public static MailBean generateBody(String trId, MailTagBuilder mailTagBuilder) {
//
//        /************************************************************************
//         * MODIFICACION PARA LEER DE BBDD LOS ASUNTOS DE LOS EMAILS:            *
//         * se pasa cómo parámetro "mailTagBuilder" a la función "loadSubject",  *
//         * que contiene un mapa con el cuerpo, el asunto y la plantilla html    *
//         * de la alarma seleccionada en el formulario.                          *
//         ************************************************************************/
//
//        String preSubject = loadSubject(mailTagBuilder/*mailTagBuilder.getHTML_FILE_ENUM()*/);
//        log.debug("[{}] preSubject = [{}]", trId, preSubject);
//        String transformedSubject = mailTagBuilder.replaceTags(preSubject);
//        log.debug("[{}] transformedSubject = [{}]", trId, transformedSubject);
//        String preBody = loadHtmlBody(mailTagBuilder.getHtmlFileEnum());
//        String transformedBody = mailTagBuilder.replaceTags(preBody);
//        return new MailBean(transformedBody, transformedSubject);
//    }
//
//
//    private static String loadHtmlBody(HtmlFileEnum htmlFileEnum) {
//        ClassLoader classLoader = MailTemplateLoader.class.getClassLoader();
//        InputStream inputStream = classLoader.getResourceAsStream(RESOURCE_FOLDER +
//                File.separator + htmlFileEnum.name() + HTML_EXTENSION);
//        return new BufferedReader(
//                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
//                .lines()
//                .collect(Collectors.joining("\n"));
//    }
//
//    private static String loadSubject(MailTagBuilder mailTagBuilder/*HtmlFileEnum htmlFileEnum*/) {
//        Map<String, String> mapTags = mailTagBuilder.getMap();
//        String subjectRaw = mailTagBuilder.getHtmlFileEnum().name();//mapTags.get("%ID_PROYECTO%");
//        String[] subjectParts = subjectRaw.split("_");
//        StringBuilder subject= new StringBuilder();
//        for(String part: subjectParts){
//            subject.append(part).append(" ");
//        }
//
//
//        /**********************************************************************
//         * MODIFICACION PARA LEER DE BBDD LOS ASUNTOS DE LOS EMAILS:          *
//         * al recibir "mailTagBuilder", se recibe el mapa asociado a este,    *
//         * por lo que se busca mediante la "key" el asunto contenido          *
//         * y se devuelve.                                                     *
//         **********************************************************************/
//
//        ClassLoader classLoader = MailTemplateLoader.class.getClassLoader();
//        InputStream inputStream = classLoader.getResourceAsStream(RESOURCE_FOLDER +
//                                  File.separator + subject/*htmlFileEnum.name() + TXT_EXTENSION*/);
//
//
//        /*NOTA: En la variable "InputStream" se añade el asunto del mapa y se quita la plantilla txt que se estaba
//         leyendo junto con el código siguiente, que realiza un buffer para leer dicha plantilla.*/
//
//        /*String body = new BufferedReader(
//                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
//                .lines()
//                .collect(Collectors.joining("\n"));
//        log.debug("[{}] body found:\n{}", trId, body);*/
//
//        return subject.toString()/*body*/;
//    }
//
//}

package es.futurespace.intranet.email.templates;

import com.microsoft.graph.models.FileAttachment;
import es.futurespace.intranet.email.templates.tags.MailTagBuilder;
import es.futurespace.intranet.utils.enums.HtmlFileEnum;
import lombok.extern.log4j.Log4j2;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

/* El objetivo de la clase es cargar plantillas de correo HTML, reemplazar etiquetas dinámicas extraer imágenes
inline referenciadas con cid y generar un objeto MailBean con el cuerpo HTML, el asunto transformado y los
adjuntos inline. */
@Log4j2
public class MailTemplateLoader {

    private static final String RESOURCE_FOLDER = "mailtemplates";
    private static final String PATH = "/";
    private static final String FOOTER_HTML = "<!-- FOOTER_PLACEHOLDER -->";
    private static final String HEADER_HTML = "<!-- HEADER_PLACEHOLDER -->";
    private static final String HTML_EXTENSION = ".html";
    private static final String[] SUPPORTED_IMAGE_EXTENSIONS = { "png", "jpg", "jpeg" };

    private MailTemplateLoader() {
    }

    /**
     * Construye el correo completo con cuerpo HTML, asunto, y adjuntos inline.
     * @param trId Nombre del email hasta la arroba
     * @param mailTagBuilder Contenido de las etiquetas necesarias para rellenar el cuerpo del mensaje
     * @return Devuelve un objeto MAilBean con el cuerpo, el asunto y las imágenes adjuntas
     */
    public static MailBean generateBody(String trId, MailTagBuilder mailTagBuilder) {

        // carga un texto base para el asunto desde el nombre del archivo HTML y reemplaza la eqtiqueta
        String preSubject = loadSubject(mailTagBuilder);
        String transformedSubject = mailTagBuilder.replaceTags(preSubject);

        // Se carga el contenido de la plantilla html y reemplaza las etiquetas del body
        String preBody = loadHtmlBody(mailTagBuilder.getHtmlFileEnum());
        String transformedBody = mailTagBuilder.replaceTags(preBody);
        // Insertamos los fragmentos comunes
        transformedBody = insertHeaderFragment(transformedBody);
        transformedBody = insertFooterFragment(transformedBody);

        // Llama al método para busca imágenes embebidas y empaquetarlas como FileAttachment de Graph.
        List<FileAttachment> inlineAttachments = extractInlineImages(transformedBody);

        return new MailBean(transformedBody, transformedSubject, inlineAttachments);
    }

    /**
     * Inserta el encabezado común en el contenido HTML del mensaje.
     * @param htmlContent el contenido del cuerpo del mensaje
     * @return HTML con el header insertado
     */
    private static String insertHeaderFragment(String htmlContent) {

        // Busca un archivo como mailtemplates/NOMBRE.html en la ruta de nuestro proyecto --> src/main/resource/
        String fragmentPath = RESOURCE_FOLDER + PATH + "HEADER_IMAGENES_BODY.html";

        InputStream inputStream = getInputStream(fragmentPath);
        if (inputStream == null) {
            log.warn("No se encontró el fragmento HTML común para el header.");
            return htmlContent;
        }

        String headerFragment = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

        return htmlContent.replace(HEADER_HTML, headerFragment);
    }

    /**
     * Se encarga de insertar el footer con las imágenes adjuntas inline en el cuerpo del mensaje
     * @param htmlContent el contenido del cuerpo del mensaje
     * @return
     */
    private static String insertFooterFragment(String htmlContent) {

        // Busca un archivo como mailtemplates/NOMBRE.html en la ruta de nuestro proyecto --> src/main/resource/
        String fragmentPath = RESOURCE_FOLDER + PATH + "FOOTER_IMAGENES_INTRANET.html";

        InputStream inputStream = getInputStream(fragmentPath);
        if (inputStream == null) {
            log.warn("No se encontró el fragmento HTML común para el footer.");
            return htmlContent;
        }

        String footerFragment = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

        return htmlContent.replace(FOOTER_HTML, footerFragment);
    }

    /**
     * Lee el contenido HTML del archivo de plantilla.
     * @param htmlFileEnum el contenido del cuerpo del mensaje
     * @return
     */
    private static String loadHtmlBody(HtmlFileEnum htmlFileEnum) {

        // Busca un archivo como mailtemplates/NOMBRE.html en la ruta de nuestro proyecto --> src/main/resource/
        InputStream inputStream = getInputStream(RESOURCE_FOLDER + PATH + htmlFileEnum.name() + HTML_EXTENSION);

        if (inputStream == null) throw new RuntimeException("HTML template not found");

        // Lo convierte a String línea por línea
        return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));
    }

    /**
     * Generar un asunto base a partir del nombre del archivo HTML. Si la plantilla se llama WELCOME_EMAIL, el asunto
     * será "WELCOME EMAIL". Esto luego se procesa con replaceTags() para insertar dinámicamente nombres, fechas, etc.
     * @param mailTagBuilder Etiquetas del email.
     * @return
     */
    private static String loadSubject(MailTagBuilder mailTagBuilder) {

        Map<String, String> mapTags = mailTagBuilder.getMap();

        // Guarda en una variable el asunto del email
        String raw = mailTagBuilder.getHtmlFileEnum().name();

        //
        return Arrays.stream(raw.split("_"))
                .map(String::trim)
                .collect(Collectors.joining(" "));
    }

    /**
     * Detectar imágenes referenciadas como cid:nombreLogo y cargarlas como adjuntos inline compatibles con
     * Microsoft Graph.
     * @param html El contenido del cuerpo del mensaje en formato html.
     * @return Todos los archivos agregados como adjuntos en el correo.
     */
    private static List<FileAttachment> extractInlineImages(String html) {

        List<FileAttachment> attachments = new ArrayList<>();

        // Usa findCids() para detectar todos los cid:xxx en el HTML.
        Set<String> cids = findCids(html);

        // Busca en los recursos locales si existe un archivo llamado xxx.png, xxx.jpg o xxx.jpeg.
        for (String cid : cids) {
            boolean found = false;

            for (String ext : SUPPORTED_IMAGE_EXTENSIONS) {
                String fileName = cid + "." + ext;

                try (InputStream inputStream = getInputStream(fileName)) {
                    if (inputStream == null) {
                        continue; // prueba con la siguiente extensión
                    }

                    byte[] content = inputStream.readAllBytes();

                    /* Si encuentra uno, lo convierte en un FileAttachment con las propiedades adecuadas: isInline a true,
                    contentId para que coincida con el cid: del HTML, contentType (tipo MIME) */
                    FileAttachment attachment = new FileAttachment();
                    attachment.oDataType = "#microsoft.graph.fileAttachment";
                    attachment.name = fileName;
                    attachment.contentId = cid;
                    attachment.isInline = true;
                    attachment.contentType = "image/" + (ext.equals("jpg") ? "jpeg" : ext); // MIME types válidos
                    attachment.contentBytes = content;
                    attachments.add(attachment);

                    found = true;
                    break; // ya encontramos una, no seguir probando extensiones

                } catch (IOException e) {
                    log.error("Error leyendo la imagen inline '{}.{}': {}", cid, ext, e.getMessage());
                }
            }

            if (!found) {
                log.warn("No se encontró ningún recurso inline para CID '{}'", cid);
            }
        }

        return attachments;
    }

    /**
     * Extraer todos los identificadores de imágenes inline del tipo cid:nombreLogo.
     * @param html El contenido del cuerpo del mensaje en formato html.
     * @return Devuelve una lista con los identificadores de las imágenes(cids)
     */
    private static Set<String> findCids(String html) {

        Set<String> cids = new HashSet<>();

        // Expresión regular para encontrar en la ruta las imágenes
        Pattern pattern = Pattern.compile("cid:([a-zA-Z0-9_\\-.\\s]+)");
        Matcher matcher = pattern.matcher(html);

        while (matcher.find()) {
            cids.add(matcher.group(1));
        }

        return cids;
    }

    // Accede a los archivos dentro de resources, útil tanto para HTML como imágenes.
    private static InputStream getInputStream(String resourcePath) {

        return MailTemplateLoader.class.getClassLoader().getResourceAsStream(resourcePath);

    }

}