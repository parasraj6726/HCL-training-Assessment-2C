import java.util.Optional;

public class PatientService {
    public Optional<Patient> findById(int id) {
        return Optional.ofNullable(HospitalData.PATIENTS.get(id));
    }
}
