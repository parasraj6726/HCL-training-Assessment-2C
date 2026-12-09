import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final DoctorService doctors = new DoctorService();
    private static final PatientService patients = new PatientService();
    private static final AppointmentService appointments = new AppointmentService(doctors, patients);
    private static final ReportService reports = new ReportService();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.hasNextLine() ? in.nextLine().strip() : "11";
            running = switch (choice) {
                case "1"  -> { showDoctors(); yield true; }
                case "2"  -> { searchDoctor(); yield true; }
                case "3"  -> { searchPatient(); yield true; }
                case "4"  -> { bookAppointment(); yield true; }
                case "5"  -> { printAppointments(appointments.all()); yield true; }
                case "6"  -> { searchAppointment(); yield true; }
                case "7"  -> { cancelAppointment(); yield true; }
                case "8"  -> { printAppointments(appointments.today()); yield true; }
                case "9"  -> { reports.printReport(appointments.all()); yield true; }
                case "10" -> { reports.generateAsync(appointments.all()); yield true; }
                case "11" -> { System.out.println("Thank you. Goodbye!"); yield false; }
                default   -> { System.out.println("Invalid choice. Please enter 1-11."); yield true; }
            };
        }
    }

    private static void printMenu() {
        System.out.println("""

                =====================================
                HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                1. Display All Doctors
                2. Search Doctor By Specialization
                3. Search Patient By ID
                4. Book Appointment
                5. Display All Appointments
                6. Search Appointment By ID
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Generate Hospital Report
                10. Generate Async Report
                11. Exit""");
        System.out.print("Enter Your Choice: ");
    }

    private static void showDoctors() {
        doctors.displayAll();
        System.out.println("\n--- Doctors with fee above Rs.600 ---");
        doctors.print(doctors.feeAboveSix00());
        System.out.println("\n--- Doctors sorted by fee (low to high) ---");
        doctors.print(doctors.sortedByFee());
    }

    private static void searchDoctor() {
        System.out.print("Enter specialization: ");
        String key = in.nextLine();
        if (key.isBlank()) { System.out.println("Specialization cannot be empty."); return; }
        doctors.print(doctors.searchBySpecialization(key));
    }

    private static void searchPatient() {
        readInt("Enter Patient ID: ").ifPresent(id ->
                patients.findById(id).ifPresentOrElse(
                        p -> System.out.printf("Patient ID: %d | Name: %s | Age: %d | Phone: %s%n",
                                p.id(), p.name(), p.age(), p.phone()),
                        () -> System.out.println("Patient not found with ID " + id)));
    }

    private static void bookAppointment() {
        System.out.println("========== BOOK APPOINTMENT ==========");
        var patientId = readInt("Enter Patient ID: ");
        var doctorId = readInt("Enter Doctor ID: ");
        if (patientId.isEmpty() || doctorId.isEmpty()) return;

        LocalDate date;
        LocalTime time;
        try {
            System.out.print("Enter Date (yyyy-MM-dd): ");
            date = LocalDate.parse(in.nextLine().strip());
            System.out.print("Enter Time (HH:mm): ");
            time = LocalTime.parse(in.nextLine().strip());
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date/time format. Use yyyy-MM-dd and HH:mm (e.g. 2026-12-10, 10:30).");
            return;
        }

        BookingResult result = appointments.book(patientId.getAsInt(), doctorId.getAsInt(), date, time);
        switch (result) {
            case BookingResult.Booked b -> {
                System.out.println("========== CONFIRMATION ==========");
                printAppointment(b.appointment());
                System.out.println("Appointment booked successfully!");
            }
            case BookingResult.Rejected r -> System.out.println("Booking failed: " + r.reason());
        }
    }

    private static void searchAppointment() {
        readInt("Enter Appointment ID: ").ifPresent(id ->
                appointments.findById(id).ifPresentOrElse(
                        Main::printAppointment,
                        () -> System.out.println("No appointment found with ID " + id)));
    }

    private static void cancelAppointment() {
        readInt("Enter Appointment ID to cancel: ")
                .ifPresent(id -> System.out.println(appointments.cancel(id)));
    }

    private static void printAppointments(List<Appointment> list) {
        if (list.isEmpty()) { System.out.println("No appointments found."); return; }
        list.forEach(a -> { printAppointment(a); System.out.println("-------------------------------------"); });
    }

    private static void printAppointment(Appointment a) {
        System.out.printf("""
                Appointment ID  : %d
                Patient Name    : %s
                Doctor Name     : %s
                Appointment     : %s
                Time            : %s
                Consultation Fee: Rs.%d
                Status          : %s
                """, a.id(), a.patientName(), a.doctorName(), a.prettyDate(), a.prettyTime(), a.fee(), a.status());
    }

    private static java.util.OptionalInt readInt(String prompt) {
        System.out.print(prompt);
        String line = in.nextLine().strip();
        if (line.isBlank()) { System.out.println("Input cannot be empty."); return java.util.OptionalInt.empty(); }
        try {
            return java.util.OptionalInt.of(Integer.parseInt(line));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return java.util.OptionalInt.empty();
        }
    }
}
