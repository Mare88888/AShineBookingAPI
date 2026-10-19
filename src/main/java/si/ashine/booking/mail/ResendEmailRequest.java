package si.ashine.booking.mail;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ResendEmailRequest(
        String from,
        List<String> to,
        @JsonProperty("reply_to") String replyTo,
        String subject,
        String html
) {
}
