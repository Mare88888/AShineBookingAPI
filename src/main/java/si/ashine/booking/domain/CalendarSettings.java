package si.ashine.booking.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "calendar_settings")
public class CalendarSettings {

    @Id
    private Integer id;

    @Column(name = "buffer_minutes", nullable = false)
    private int bufferMinutes;

    public CalendarSettings() {
    }

    public Integer getId() {
        return id;
    }

    public int getBufferMinutes() {
        return bufferMinutes;
    }

    public void setBufferMinutes(int bufferMinutes) {
        this.bufferMinutes = bufferMinutes;
    }
}
