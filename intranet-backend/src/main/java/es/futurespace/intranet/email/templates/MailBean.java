//package es.futurespace.intranet.email.templates;
//
//
//import com.microsoft.graph.models.Message;
//import lombok.Getter;
//
//@Getter
//public class MailBean extends Message {
//
//    private final String body;
//    private final String subject;
//
//    public MailBean(String body, String subject) {
//        this.body = body;
//        this.subject = subject;
//    }
//
//    @Override
//    public String toString() {
//        return "MailBean{" +
//                "body='" + body + '\'' +
//                ", subject='" + subject + '\'' +
//                '}';
//    }
//}
//

package es.futurespace.intranet.email.templates;

import com.microsoft.graph.models.FileAttachment;
import com.microsoft.graph.models.Message;
import lombok.Getter;

import java.util.List;

@Getter
public class MailBean extends Message {

    private final String body;
    private final String subject;
    private final List<FileAttachment> inlineAttachments;

    public MailBean(String body, String subject, List<FileAttachment> inlineAttachments) {
        this.body = body;
        this.subject = subject;
        this.inlineAttachments = inlineAttachments;
    }

    @Override
    public String toString() {
        return "MailBean{" +
                "body='" + body + '\'' +
                ", subject='" + subject + '\'' +
                ", inlineAttachments=" + inlineAttachments +
                '}';
    }
}