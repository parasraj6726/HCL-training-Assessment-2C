import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class AppointmentService {
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final List<Appointment> appointments = new ArrayList<>();

    private final AtomicInteger counter = new AtomicInteger(5000);
    private final Supplier<Integer> idSupplier = counter::incrementAndGet; // first ID = 5001

    public AppointmentService(DoctorService doctorService, PatientService patientService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    public BookingResult book(int patientId, int doctorId, LocalDate date, LocalTime time) {
        Optional<Patient> patient = patientService.findById(patientId);
        if (patient.isEmpty()) return new BookingResult.Rejected("Invalid Patient ID: " + patientId);

        Optional<Doctor> doctor = doctorService.findById(doctorId);
        if (doctor.isEmpty()) return new BookingResult.Rejected("Invalid Doctor ID: " + doctorId);

        if (date.isBefore(LocalDate.now()))
            return new BookingResult.Rejected("Cannot book an appointment in the past.");

        boolean clash = appointments.stream().anyMatch(a ->
                a.doctorId() == doctorId && a.date().equals(date)
                        && a.time().equals(time) && a.status() == Status.BOOKED);
        if (clash)
            return new BookingResult.Rejected(doctor.get().name() + " is already booked on "
                    + date + " at " + time + ". Please choose another slot.");

        var d = doctor.get();
        var appt = new Appointment(idSupplier.get(), d.id(), patient.get().name(), d.name(),
                date, time, d.fee(), Status.BOOKED);   // fee calculated automatically from the doctor
        appointments.add(appt);
        return new BookingResult.Booked(appt);
    }

    public List<Appointment> all() { return List.copyOf(appointments); }

    public Optional<Appointment> findById(int id) {
        return appointments.stream().filter(a -> a.id() == id).findFirst();
    }

    /** @return message describing the result of the cancellation */
    public String cancel(int id) {
        for (int i = 0; i < appointments.size(); i++) {
            var a = appointments.get(i);
            if (a.id() == id) {
                if (a.status() == Status.CANCELLED) return "Appointment " + id + " is already cancelled.";
                appointments.set(i, a.cancelled());
                return "Appointment " + id + " cancelled successfully!";
            }
        }
        return "No appointment found with ID " + id;
    }

    public List<Appointment> today() {
        LocalDate today = LocalDate.now();
        return appointments.stream()
                .filter(a -> a.date().equals(today))
                .filter(a -> a.status() == Status.BOOKED)
                .toList();
    }
}
