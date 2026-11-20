package si.ashine.booking.mail;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ResendMailClient {

    private static final Logger log = LoggerFactory.getLogger(ResendMailClient.class);

    private final MailProperties properties;
    private final RestClient resend;

    public ResendMailClient(MailProperties properties) {
        this.properties = properties;
        this.resend = RestClient.builder()
                .baseUrl("https://api.resend.com")
                .build();
    }

    public void sendOwner(String customerEmail, RenderedBookingMail mail) {
        send(properties.getOwnerTo(), customerEmail, mail.ownerSubject(), mail.ownerHtml());
    }

    public void sendCustomer(String customerEmail, RenderedBookingMail mail) {
        send(customerEmail, properties.getOwnerTo(), mail.customerSubject(), mail.customerHtml());
    }

    public void sendReminder(String customerEmail, String subject, String html) {
        send(customerEmail, properties.getOwnerTo(), subject, html);
    }

    void send(String to, String replyTo, String subject, String html) {
        if (!properties.isConfigured()) {
            log.warn("RESEND_API_KEY is not set; skipping email '{}'", subject);
            return;
        }
        resend.post()
                .uri("/emails")
                .header("Authorization", "Bearer " + properties.getResendApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ResendEmailRequest(
                        properties.getFrom(),
                        List.of(to),
                        replyTo,
                        subject,
                        html
                ))
                .retrieve()
                .toBodilessEntity();
    }
}
