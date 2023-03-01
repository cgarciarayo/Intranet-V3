package es.futurespace.intranet.dto.mail;

import java.util.Arrays;
import java.util.Objects;

/**
 * Clase con los campos que tiene un correo
 */
public class MailDTO {

    private String to;
    private String[] ccArray;
    private String cc;
    private String subject;
    private String body;

    public MailDTO(String to, String cc, String subject, String body) {
        this.to = to;
        this.cc = cc;
        this.subject = subject;
        this.body = body;
    }

    public MailDTO(String to, String[] ccArray, String subject, String body) {
        this.to = to;
        this.ccArray = ccArray;
        this.subject = subject;
        this.body = body;
    }


    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MailDTO)) return false;
        MailDTO mail = (MailDTO) o;
        return Objects.equals(getTo(), mail.getTo()) &&
                Arrays.equals(ccArray, mail.ccArray) &&
                Objects.equals(getCc(), mail.getCc()) &&
                Objects.equals(getSubject(), mail.getSubject()) &&
                Objects.equals(getBody(), mail.getBody());
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(getTo(), getCc(), getSubject(), getBody());
        result = 31 * result + Arrays.hashCode(ccArray);
        return result;
    }

    @Override
    public String toString() {
        return "Mail{" +
                "to='" + to + '\'' +
                ", ccArray=" + Arrays.toString(ccArray) +
                ", cc='" + cc + '\'' +
                ", subject='" + subject + '\'' +
                ", body='" + body + '\'' +
                '}';
    }

    public String[] getCcArray() {
        return ccArray;
    }

    public void setCcArray(String[] ccArray) {
        this.ccArray = ccArray;
    }
}
