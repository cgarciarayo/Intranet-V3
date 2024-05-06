package es.futurespace.intranet.email;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.URLDataSource;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class EmailSender {

    private static final Logger log = LogManager.getLogger();

    public static void send(String trId, String localHostName, String from, String personal, String to, String subject, String htmlBody)
            throws NamingException, MessagingException, IOException {
        String[] host = to.split("@");
        String[] mx;
        mx = getMX(host[1]);
        log.debug("[{}] MX found for address {}", trId, to);
        int mxIndex = 0;
        for (String mxx : mx) {
            log.debug("[{}] MX: {}", trId, mxx);

            Properties props = new Properties();
            props.setProperty("mail.smtp.host", mx[0]);
            props.setProperty("mail.debug", "true");
            props.setProperty("mail.smtp.starttls.enable", "true");
            props.setProperty("mail.smtp.localhost", localHostName);
            Session session = Session.getInstance(props);

            MimeBodyPart imagePart = new MimeBodyPart();
            String cid = java.util.UUID.randomUUID().toString();
            ClassLoader classLoader = EmailSender.class.getClassLoader();
            URL resource = classLoader.getResource("Future_Space_logo.png");
            DataSource ds = new URLDataSource(resource);
            log.debug("[{}] URL Resource = {}", trId, resource);
            imagePart.setDataHandler(new DataHandler(ds));
            imagePart.setContentID("<" + cid + ">");
            imagePart.setDisposition(MimeBodyPart.INLINE);
            imagePart.setFileName("Future_Space_logo.png");
            MimeMessage msg = new MimeMessage(session);
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");
            msg.addHeader("format", "flowed");
            msg.addHeader("Content-Transfer-Encoding", "8bit");
            msg.setFrom(new InternetAddress(from, personal));
            msg.setReplyTo(InternetAddress.parse(from, true));
            msg.setSubject(subject, StandardCharsets.UTF_8.name());

            msg.setSentDate(new Date());
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
            MimeBodyPart messageBodyPart = new MimeBodyPart();
            htmlBody = htmlBody.replace("cid:", "cid:" + cid);
            messageBodyPart.setContent(htmlBody, "text/html; charset=utf-8");
            Multipart multipart = new MimeMultipart("related");
            multipart.addBodyPart(messageBodyPart);
            multipart.addBodyPart(imagePart);
            msg.setContent(multipart);

            if (log.isDebugEnabled()) {
                log.debug("[{}] Sending email. From:[{}], To:[{}], Subject:[{}], Body:[{}]",
                        trId, from, to, subject, htmlBody);
            } else {
                log.info("[{}] Sending email. From:[{}], To:[{}], Subject:[{}]",
                        trId, from, to, subject);
            }
            try {
                Transport.send(msg);
            } catch (SendFailedException e) {
                log.error("[{}] {}. Cause: {}", trId, e.getClass().getSimpleName(),
                        e.getMessage());
                //TODO: lanzar excepcion custom
                throw e;
            } catch (MessagingException e) {
                if (mxIndex >= mx.length - 1) {//se han recorrido todos los mx disponibles, ya. en este momento se estará en el último disponible
                    log.error("[{}] No more MX available for address [{}]", trId, to);
                    throw e;
                }
                log.error("[{}] Email could not be sent. Cause: {}:{}", trId, e.getClass().getSimpleName(),
                        e.getMessage());
                log.warn("[{}] Trying with next MX...", trId);
                mxIndex++;
                continue;
            }
            log.info("[{}] email sent correctly. From:[{}], To:[{}], Subject:[{}]",
                    trId, from, to, subject);
            break;
        }
    }


    private static String[] getMX(String domainName) throws NamingException {
        Hashtable<String, Object> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.dns.DnsContextFactory");
        env.put(Context.PROVIDER_URL, "dns:");
        DirContext ctx = new InitialDirContext(env);
        Attributes attribute = ctx.getAttributes(domainName, new String[]{"MX"});
        Attribute attributeMX = attribute.get("MX");
        if (attributeMX == null) {
            return (new String[]{domainName});
        }
        // Preference Values(matrizPrefHostname[0]) and Host Names(matrizPrefHostname[1])
        String[][] matrizPrefHostname = new String[attributeMX.size()][2];
        for (int i = 0; i < attributeMX.size(); i++) {
            matrizPrefHostname[i] = ("" + attributeMX.get(i)).split("\\s+");
        }
        Arrays.sort(matrizPrefHostname, Comparator.comparingInt(o -> Integer.parseInt(o[0])));
        String[] sortedHostNames = new String[matrizPrefHostname.length];
        for (int i = 0; i < matrizPrefHostname.length; i++) {
            sortedHostNames[i] = matrizPrefHostname[i][1].endsWith(".") ?
                    matrizPrefHostname[i][1].substring(0, matrizPrefHostname[i][1].length() - 1) : matrizPrefHostname[i][1];
        }
        return sortedHostNames;
    }

}
