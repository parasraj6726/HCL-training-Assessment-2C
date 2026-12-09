# Smart Hospital Appointment Management System

Console-based Java application (Core Java only, Java 21) for managing doctors, patients,
appointments and hospital reports.

## Run
```bash
javac -d out src/*.java
java -cp out Main
```
Requires JDK 21 or newer (pattern matching for `switch`).

## Project structure
| File | Purpose |
|------|---------|
| `Main.java` | Menu loop, input handling, console output |
| `HospitalData.java` | Predefined doctors (`List.of`) and patients (`Map.of`) |
| `Doctor`, `Patient`, `Appointment` | Records |
| `Status` | `BOOKED` / `CANCELLED` enum |
| `BookingResult` | Sealed interface: `Booked` / `Rejected` |
| `DoctorService` | List, search, filter (fee > 600), sort by fee |
| `PatientService` | Patient lookup returning `Optional` |
| `AppointmentService` | Book, search, cancel, today's list, duplicate-slot check |
| `ReportService` | Analytics (Collectors) and async report |

## Module coverage
**Module 1:** display / search by specialization / fee > 600 filter / sort by fee (all via Stream API),
`Predicate`, `Function`, `Consumer`, `Supplier`, method references, records, `List.of()` / `Map.of()`.
Menu option 1 shows all doctors, then the fee-above-600 and fee-sorted lists. Patient search is option 3.

**Module 2:** booking by patient + doctor ID (`Optional` for invalid IDs), automatic fee from the doctor,
duplicate-slot prevention (same doctor + date + time, ignoring cancelled bookings), search, cancel, today's
appointments, `LocalDate` / `LocalTime`, switch expressions, sealed interface + pattern-matching `switch`,
`strip()` / `isBlank()`.

**Module 3:** total / booked / cancelled counts, revenue (booked only), busiest doctor, `groupingBy`,
async report: two `Callable` tasks on an `ExecutorService` (statistics + revenue) returning `Future`s,
combined with `CompletableFuture.supplyAsync` -> `thenApply` -> `thenAccept`. Text blocks and `var` used throughout.

## Notes
- All report values are calculated dynamically from the appointment list; nothing is hard-coded.
- The assignment lists no patients, so sample patients 201-205 were added (201 = Rahul, as in the sample output).
- Past dates are rejected when booking.
- Data is in memory only; it resets when the app exits.

## Sample session
```
Enter Patient ID: 201
Enter Doctor ID: 101
Enter Date (yyyy-MM-dd): 2026-12-10
Enter Time (HH:mm): 10:30
========== CONFIRMATION ==========
Appointment ID  : 5001
Patient Name    : Rahul
Doctor Name     : Dr. Amit
Appointment     : 10-12-2026
Time            : 10:30 AM
Consultation Fee: Rs.800
Status          : BOOKED
Appointment booked successfully!
```
