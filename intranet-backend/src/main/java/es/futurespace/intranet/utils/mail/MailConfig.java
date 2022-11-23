package es.futurespace.intranet.utils.mail;


import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
public class MailConfig {

    @Bean(name = "mockMailSender")
    @ConditionalOnProperty(name = "spring.mail.host",
            havingValue = "foo",
            matchIfMissing = true)
    public MailSender mockMailSender() {
        return new MockMailSender();
    }

    @Bean(name = "smtpMailSender")
    @ConditionalOnProperty(name = "spring.mail.host")
    public MailSender smtpMailSender(JavaMailSender javaMailSender) {
        SmtpMailSender mailSender = new SmtpMailSender();
        mailSender.setJavaMailSender(javaMailSender);
        return mailSender;
    }
}