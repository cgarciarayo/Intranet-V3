package es.futurespace.intranet.email.templates;


import com.microsoft.graph.models.Message;
import lombok.Getter;

@Getter
public class MailBean extends Message {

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

