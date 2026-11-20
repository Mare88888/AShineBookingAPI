package si.ashine.booking.mail;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import si.ashine.booking.availability.AvailabilityCalculator;
import si.ashine.booking.domain.Appointment;
import si.ashine.booking.domain.AppointmentStatus;

@Component
public class ReminderMailRenderer {

    private static final ZoneId ZONE = AvailabilityCalculator.ZONE;
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public RenderedReminderMail render(Appointment appointment, String serviceLabel, ReminderDay day) {
        boolean english = "en".equals(appointment.getLocale());
        Copy copy = english ? Copy.EN : Copy.SL;
        boolean pending = appointment.getStatus() == AppointmentStatus.PENDING;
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

        StringBuilder html = new StringBuilder();
        html.append("<h2>").append(copy.heading(day)).append("</h2>");
        html.append("<p>").append(BookingMailRenderer.escape(copy.greeting(appointment.getName()))).append("</p>");
        html.append("<p>").append(copy.intro(day)).append("</p>");
        if (pending) {
            html.append("<p>").append(copy.pendingNote).append("</p>");
        }
        html.append("<ul>");
        html.append("<li>").append(copy.service).append(": ").append(BookingMailRenderer.escape(service)).append("</li>");
        if (hasText(appointment.getCarType())) {
            html.append("<li>").append(copy.car).append(": ")
                    .append(BookingMailRenderer.escape(appointment.getCarType())).append("</li>");
        }
        if (hasText(location)) {
            html.append("<li>").append(copy.location).append(": ")
                    .append(BookingMailRenderer.escape(location)).append("</li>");
        }
        html.append("<li>").append(copy.when).append(": ").append(BookingMailRenderer.escape(when)).append("</li>");
        html.append("</ul>");
        html.append("<p>").append(copy.closing).append("</p>");
        html.append("<p>").append(copy.signoff).append("</p>");
        return new RenderedReminderMail(copy.subject(day), html.toString());
    }

    private static String locationLabel(Copy copy, String locationType, String distance, String streetAddress) {
        if (!hasText(locationType)) {
            return "";
        }
        if ("our-location".equals(locationType)) {
            return copy.locationOur;
        }
        String label = !hasText(distance)
                ? copy.locationMobile
                : copy.locationMobile + " (−" + distance + " km)";
        if (!hasText(streetAddress)) {
            return label;
        }
        return label + ", " + streetAddress.trim();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private enum Copy {
        EN(
                "Service",
                "Car",
                "Location",
                "When",
                "At our location",
                "We come to you",
                "This time is held for you. We will contact you if anything still needs confirming.",
                "If you need to change or cancel, reply to this email or call us.",
                "Best regards,<br>A-Shine"
        ) {
            @Override
            String subject(ReminderDay day) {
                return day == ReminderDay.SAME_DAY
                        ? "Your A-Shine appointment is today"
                        : "Your A-Shine appointment is tomorrow";
            }

            @Override
            String heading(ReminderDay day) {
                return day == ReminderDay.SAME_DAY ? "See you today" : "See you tomorrow";
            }

            @Override
            String intro(ReminderDay day) {
                return day == ReminderDay.SAME_DAY
                        ? "This is a reminder that your appointment is today."
                        : "This is a reminder that your appointment is tomorrow.";
            }

            @Override
            String greeting(String name) {
                return "Hi " + name + ",";
            }
        },
        SL(
                "Storitev",
                "Vozilo",
                "Lokacija",
                "Termin",
                "Pri nas",
                "Pridevamo do vas",
                "Ta čas je za vas zadržan. Če bo treba še kaj potrditi, vas kontaktiramo.",
                "Če želite termin prestaviti ali preklicati, odgovorite na to e-pošto ali nas pokličite.",
                "Lep pozdrav,<br>A-Shine"
        ) {
            @Override
            String subject(ReminderDay day) {
                return day == ReminderDay.SAME_DAY
                        ? "Danes imate termin pri A-Shine"
                        : "Jutri imate termin pri A-Shine";
            }

            @Override
            String heading(ReminderDay day) {
                return day == ReminderDay.SAME_DAY ? "Se vidimo danes" : "Se vidimo jutri";
            }

            @Override
            String intro(ReminderDay day) {
                return day == ReminderDay.SAME_DAY
                        ? "Opomnik: vaš termin je danes."
                        : "Opomnik: vaš termin je jutri.";
            }

            @Override
            String greeting(String name) {
                return "Pozdravljeni " + name + ",";
            }
        };

        final String service;
        final String car;
        final String location;
        final String when;
        final String locationOur;
        final String locationMobile;
        final String pendingNote;
        final String closing;
        final String signoff;

        Copy(
                String service,
                String car,
                String location,
                String when,
                String locationOur,
                String locationMobile,
                String pendingNote,
                String closing,
                String signoff
        ) {
            this.service = service;
            this.car = car;
            this.location = location;
            this.when = when;
            this.locationOur = locationOur;
            this.locationMobile = locationMobile;
            this.pendingNote = pendingNote;
            this.closing = closing;
            this.signoff = signoff;
        }

        abstract String subject(ReminderDay day);

        abstract String heading(ReminderDay day);

        abstract String intro(ReminderDay day);

        abstract String greeting(String name);
    }
}
