import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class ReportService {

    public record Stats(long total, long booked, long cancelled, String topDoctor, Map<String, Long> perDoctor) {}

    public Map<String, Long> countByDoctor(List<Appointment> list) {
        return list.stream().collect(Collectors.groupingBy(
                Appointment::doctorName, LinkedHashMap::new, Collectors.counting()));
    }

    public Map<String, List<Appointment>> groupByDoctor(List<Appointment> list) {
        return list.stream().collect(Collectors.groupingBy(Appointment::doctorName));
    }

    public long totalRevenue(List<Appointment> list) {
        return list.stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToLong(Appointment::fee)
                .sum();
    }

    public Stats stats(List<Appointment> list) {
        long booked = list.stream().filter(a -> a.status() == Status.BOOKED).count();
        var perDoctor = countByDoctor(list);
        String top = perDoctor.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + ")")
                .orElse("N/A");
        return new Stats(list.size(), booked, list.size() - booked, top, perDoctor);
    }

    public String buildReport(Stats s, long revenue) {
        String doctorLines = s.perDoctor().entrySet().stream()
                .map(e -> String.format("%-10s : %d", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));
        if (doctorLines.isEmpty()) doctorLines = "(no appointments yet)";

        return """
                ========== HOSPITAL REPORT ==========
                Total Appointments : %d
                Booked Appointments : %d
                Cancelled : %d
                Total Revenue : Rs.%d
                Busiest Doctor : %s

                Doctor Wise Appointments:
                %s

                Report Generated Successfully!
                """.formatted(s.total(), s.booked(), s.cancelled(), revenue, s.topDoctor(), doctorLines);
    }

    public void printReport(List<Appointment> list) {
        System.out.print(buildReport(stats(list), totalRevenue(list)));
    }

    /**
     * Two background tasks (statistics + revenue) run as Callables on an ExecutorService.
     * A CompletableFuture then combines them, builds the report (thenApply) and prints it (thenAccept).
     */
    public void generateAsync(List<Appointment> source) {
        List<Appointment> snapshot = List.copyOf(source);
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            Callable<Stats> statsTask = () -> {
                pause(800);
                System.out.println("[" + Thread.currentThread().getName() + "] statistics calculated");
                return stats(snapshot);
            };
            Callable<Long> revenueTask = () -> {
                pause(500);
                System.out.println("[" + Thread.currentThread().getName() + "] revenue calculated");
                return totalRevenue(snapshot);
            };

            Future<Stats> statsFuture = executor.submit(statsTask);
            Future<Long> revenueFuture = executor.submit(revenueTask);
            System.out.println("Report generation started in background...");

            CompletableFuture<Void> done = CompletableFuture
                    .supplyAsync(() -> {
                        try {
                            return buildReport(statsFuture.get(), revenueFuture.get());
                        } catch (InterruptedException | ExecutionException e) {
                            throw new CompletionException(e);
                        }
                    }, executor)
                    .thenApply(text -> "\n[ASYNC REPORT]\n" + text)
                    .thenAccept(System.out::print);

            done.join();
        } finally {
            executor.shutdown();
        }
    }

    private static void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
