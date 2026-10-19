package si.ashine.booking.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public class MailProperties {

    private String resendApiKey = "";
    private String from = "A-Shine <bookings@ashine.si>";
    private String ownerTo = "info.ashine@gmail.com";

    public String getResendApiKey() {
        return resendApiKey;
    }

    public void setResendApiKey(String resendApiKey) {
        this.resendApiKey = resendApiKey == null ? "" : resendApiKey.trim();
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from == null || from.isBlank() ? "A-Shine <bookings@ashine.si>" : from.trim();
    }

    public String getOwnerTo() {
        return ownerTo;
    }

    public void setOwnerTo(String ownerTo) {
        this.ownerTo = ownerTo == null || ownerTo.isBlank() ? "info.ashine@gmail.com" : ownerTo.trim();
    }

    public boolean isConfigured() {
        return !resendApiKey.isBlank();
    }
}
