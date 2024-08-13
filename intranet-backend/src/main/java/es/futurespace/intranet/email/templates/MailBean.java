package es.futurespace.intranet.email.templates;


import lombok.Getter;

@Getter
public class MailBean {

    private final String body;
    private final String subject;

    public MailBean(String body, String subject) {
        this.body = body;
        this.subject = subject;
    }

    @Override
    public String toString() {
        return "MailBean{" +
                "body='" + body + '\'' +
                ", subject='" + subject + '\'' +
                '}';
    }
}

