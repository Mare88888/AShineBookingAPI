package si.ashine.booking.mail;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;

@Component
public class BookingMailRenderer {

    private static final ZoneId ZONE = AvailabilityCalculator.ZONE;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public RenderedBookingMail render(Appointment appointment, String serviceLabel) {
        boolean english = "en".equals(appointment.getLocale());
        Copy copy = english ? Copy.EN : Copy.SL;
        String service = serviceLabel == null || serviceLabel.isBlank()
                ? appointment.getServiceCode()
                : serviceLabel;
        String when = appointment.getStartsAt().atZone(ZONE).format(WHEN);
        String location = locationLabel(
                copy,
                appointment.getLocationType(),
                appointment.getDistance(),
                appointment.getStreetAddress()
        );

        return new RenderedBookingMail(
                copy.ownerSubject(appointment.getName(), service),
                ownerHtml(copy, appointment, service, when, location),
                copy.customerSubject,
                customerHtml(copy, appointment, service, when, location)
        );
    }

    private static String ownerHtml(
            Copy copy,
            Appointment appointment,
            String service,
            String when,
            String location
    ) {
        StringBuilder html = new StringBuilder();
        html.append("<h2>").append(copy.ownerHeading).append("</h2>");
        html.append("<p><strong>").append(copy.name).append(":</strong> ")
                .append(escape(appointment.getName())).append("</p>");
        html.append("<p><strong>").append(copy.email).append(":</strong> ")
                .append(escape(appointment.getEmail())).append("</p>");
        if (hasText(appointment.getPhone())) {
            html.append("<p><strong>").append(copy.phone).append(":</strong> ")
                    .append(escape(appointment.getPhone())).append("</p>");
        }
        if (hasText(appointment.getCarType())) {
            html.append("<p><strong>").append(copy.car).append(":</strong> ")
                    .append(escape(appointment.getCarType())).append("</p>");
        }
        html.append("<p><strong>").append(copy.service).append(":</strong> ")
                .append(escape(service)).append("</p>");
        if (hasText(location)) {
            html.append("<p><strong>").append(copy.location).append(":</strong> ")
                    .append(escape(location)).append("</p>");
        }
        html.append("<p><strong>").append(copy.when).append(":</strong> ")
                .append(escape(when)).append("</p>");
        if (hasText(appointment.getMessage())) {
            html.append("<p><strong>").append(copy.message).append(":</strong></p><p>")
                    .append(escape(appointment.getMessage()).replace("\n", "<br>"))
                    .append("</p>");
        }
        return html.toString();
    }

    private static String customerHtml(
            Copy copy,
            Appointment appointment,
            String service,
            String when,
            String location
    ) {
        StringBuilder html = new StringBuilder();
        html.append("<h2>").append(copy.customerHeading).append("</h2>");
        html.append("<p>").append(escape(copy.greeting(appointment.getName()))).append("</p>");
        html.append("<p>").append(copy.intro).append("</p>");
        html.append("<p><strong>").append(copy.summaryTitle).append("</strong></p>");
        html.append("<ul>");
        html.append("<li>").append(copy.service).append(": ").append(escape(service)).append("</li>");
        if (hasText(appointment.getCarType())) {
            html.append("<li>").append(copy.car).append(": ")
                    .append(escape(appointment.getCarType())).append("</li>");
        }
        if (hasText(location)) {
            html.append("<li>").append(copy.location).append(": ").append(escape(location)).append("</li>");
        }
        html.append("<li>").append(copy.when).append(": ").append(escape(when)).append("</li>");
        html.append("</ul>");
        html.append("<p>").append(copy.closingIntro).append("</p>");
        html.append("<p>").append(copy.closingSignoff).append("</p>");
        return html.toString();
    }

    private static String locationLabel(Copy copy, String locationType, String distance, String streetAddress) {
        if (!hasText(locationType)) {
            return "";
        }
        if ("our-location".equals(locationType)) {
            return copy.locationOur;
        }
        String label = !hasText(distance)
                ? copy.locationMobileNoDistance
                : copy.locationMobileWithDistance(distance);
        if (!hasText(streetAddress)) {
            return label;
        }
        return label + ", " + streetAddress.trim();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#039;");
    }

    private enum Copy {
        EN(
                "New booking request",
                "We received your booking request",
                "We received your booking request - A-Shine",
                "Thank you for getting in touch. We've received your request and will get back to you soon to confirm your booking.",
                "Summary of your request:",
                "Name",
                "Email",
                "Phone",
                "Car type / model",
                "Service",
                "Location",
                "Preferred date",
                "Message",
                "At our location",
                "We come to you",
                "If you have any questions in the meantime, just reply to this email or give us a call.",
                "Best regards,<br>A-Shine"
        ) {
            @Override
            String ownerSubject(String name, String service) {
                return "Booking request from " + name + " - " + service;
            }

            @Override
            String greeting(String name) {
                return "Hi " + name + ",";
            }

            @Override
            String locationMobileWithDistance(String distance) {
                return "We come to you (−" + distance + " km)";
            }
        },
        SL(
                "Novo povpraševanje",
                "Prejeli smo vaše povpraševanje",
                "Prejeli smo vaše povpraševanje - A-Shine",
                "Hvala za vaše sporočilo. Prejeli smo vaše povpraševanje in vas bomo kmalu kontaktirali za potrditev termina.",
                "Povzetek vašega povpraševanja:",
                "Ime",
                "E-pošta",
                "Telefon",
                "Tip / model vozila",
                "Storitev",
                "Lokacija",
                "Želeni datum",
                "Sporočilo",
                "Pri nas",
                "Pridevamo do vas",
                "Če imate vmes kakršna koli vprašanja, nam preprosto odgovorite na to e-pošto ali nas pokličite.",
                "Lep pozdrav,<br>A-Shine"
        ) {
            @Override
            String ownerSubject(String name, String service) {
                return "Novo povpraševanje od " + name + " - " + service;
            }

            @Override
            String greeting(String name) {
                return "Pozdravljeni " + name + ",";
            }

            @Override
            String locationMobileWithDistance(String distance) {
                return "Pridevamo do vas (−" + distance + " km)";
            }
        };

        final String ownerHeading;
        final String customerHeading;
        final String customerSubject;
        final String intro;
        final String summaryTitle;
        final String name;
        final String email;
        final String phone;
        final String car;
        final String service;
        final String location;
        final String when;
        final String message;
        final String locationOur;
        final String locationMobileNoDistance;
        final String closingIntro;
        final String closingSignoff;

        Copy(
                String ownerHeading,
                String customerHeading,
                String customerSubject,
                String intro,
                String summaryTitle,
                String name,
                String email,
                String phone,
                String car,
                String service,
                String location,
                String when,
                String message,
                String locationOur,
                String locationMobileNoDistance,
                String closingIntro,
                String closingSignoff
        ) {
            this.ownerHeading = ownerHeading;
            this.customerHeading = customerHeading;
            this.customerSubject = customerSubject;
            this.intro = intro;
            this.summaryTitle = summaryTitle;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.car = car;
            this.service = service;
            this.location = location;
            this.when = when;
            this.message = message;
            this.locationOur = locationOur;
            this.locationMobileNoDistance = locationMobileNoDistance;
            this.closingIntro = closingIntro;
            this.closingSignoff = closingSignoff;
        }

        abstract String ownerSubject(String name, String service);

        abstract String greeting(String name);

        abstract String locationMobileWithDistance(String distance);
    }
}
