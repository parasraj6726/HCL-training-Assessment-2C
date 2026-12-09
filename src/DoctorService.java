import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class DoctorService {
    private final List<Doctor> doctors = HospitalData.DOCTORS;

    // Functional interfaces
    private final Predicate<Doctor> feeAbove600 = d -> d.fee() > 600;
    private final Function<Doctor, String> rowFormatter =
            d -> String.format("%-5d %-12s %-15s Rs.%d", d.id(), d.name(), d.specialization(), d.fee());
    private final Consumer<Doctor> rowPrinter = d -> System.out.println(rowFormatter.apply(d));

    public void displayAll() {
        System.out.printf("%-5s %-12s %-15s %s%n", "ID", "Name", "Specialization", "Fee");
        doctors.forEach(rowPrinter);
    }

    public List<Doctor> searchBySpecialization(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        String key = keyword.strip().toLowerCase();
        return doctors.stream()
                .filter(d -> d.specialization().toLowerCase().contains(key))
                .toList();
    }

    public List<Doctor> feeAboveSix00() {
        return doctors.stream().filter(feeAbove600).toList();
    }

    public List<Doctor> sortedByFee() {
        return doctors.stream().sorted(Comparator.comparingInt(Doctor::fee)).toList();
    }

    public Optional<Doctor> findById(int id) {
        return doctors.stream().filter(d -> d.id() == id).findFirst();
    }

    public void print(List<Doctor> list) {
        if (list.isEmpty()) { System.out.println("No doctors found."); return; }
        System.out.printf("%-5s %-12s %-15s %s%n", "ID", "Name", "Specialization", "Fee");
        list.forEach(rowPrinter);
    }
}
