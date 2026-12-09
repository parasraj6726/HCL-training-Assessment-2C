/** Outcome of a booking attempt: either a confirmed appointment or a rejection reason. */
public sealed interface BookingResult permits BookingResult.Booked, BookingResult.Rejected {
    record Booked(Appointment appointment) implements BookingResult {}
    record Rejected(String reason) implements BookingResult {}
}
