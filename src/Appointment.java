import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record Appointment(int id, int doctorId, String patientName, String doctorName,
                          LocalDate date, LocalTime time, int fee, Status status) {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    /** Records are immutable, so cancelling returns a new copy with the status changed. */
    public Appointment cancelled() {
        return new Appointment(id, doctorId, patientName, doctorName, date, time, fee, Status.CANCELLED);
    }

    public String prettyDate() { return date.format(DATE_FMT); }
    public String prettyTime() { return time.format(TIME_FMT).toUpperCase(); }
}
