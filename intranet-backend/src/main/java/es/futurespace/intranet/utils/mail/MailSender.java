package es.futurespace.intranet.utils.mail;


import jakarta.mail.MessagingException;
import java.util.List;

public interface MailSender {
    void send(List<String> to, List<String> cc, List<String> bcc, String subject, String body) throws MessagingException;

    void send(String to, String cc, String subject, String body) throws MessagingException;


    void send(String to, String[] cc, String subject, String body) throws MessagingException;

    void sendMassEmail(List<String> listTo, String cc, String subject, String body) throws MessagingException;
}
