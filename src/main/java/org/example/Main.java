package org.example;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class Main {

    // Records keep the model classes short and immutable.
    record Doctor(int id, String name, String specialization, int fee) {}
    record Patient(int id, String name, int age) {}

    enum Status { BOOKED, CANCELLED }

    record Appointment(int id, Patient patient, Doctor doctor,
                       LocalDate date, LocalTime time, int fee, Status status) {
        Appointment withStatus(Status newStatus) {
            return new Appointment(id, patient, doctor, date, time, fee, newStatus);
        }
    }

    // Sealed action hierarchy used when processing booking/cancellation requests.
    sealed interface AppointmentAction permits BookAction, CancelAction {}
    record BookAction(int patientId, int doctorId, LocalDate date, LocalTime time)
            implements AppointmentAction {}
    record CancelAction(int appointmentId) implements AppointmentAction {}

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    // The assignment gives a sample patient (201, Rahul), but no complete patient list.
    // These sample records make patient search and booking testable.
    private static final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 25),
            202, new Patient(202, "Priya", 24),
            203, new Patient(203, "Ananya", 22),
            204, new Patient(204, "Arjun", 28),
            205, new Patient(205, "Sneha", 23)
    );

    private static final List<Appointment> appointments = new ArrayList<>();
    private static int nextAppointmentId = 5001;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    public static void main(String[] args) {
        System.out.println("Welcome to Smart Hospital Appointment Management System!");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            // Switch expression as required by the assessment.
            String result = switch (choice) {
                case 1 -> { displayDoctors(); yield "Doctors displayed."; }
                case 2 -> { searchDoctorBySpecialization(); yield "Search completed."; }
                case 3 -> { searchPatientById(); yield "Patient search completed."; }
                case 4 -> { handleAction(readBookingAction()); yield "Booking operation completed."; }
                case 5 -> { displayAllAppointments(); yield "Appointments displayed."; }
                case 6 -> { searchAppointmentById(); yield "Appointment search completed."; }
                case 7 -> { handleAction(readCancellationAction()); yield "Cancellation operation completed."; }
                case 8 -> { displayTodaysAppointments(); yield "Today's appointments displayed."; }
                case 9 -> { generateHospitalReport(); yield "Report generated."; }
                case 10 -> { generateAsyncReport(); yield "Async report generated."; }
                case 11 -> { running = false; yield "Thank you for using the system!"; }
                default -> "Invalid choice. Please select 1 to 11.";
            };
            System.out.println("\n" + result);
        }
        scanner.close();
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
                11. Exit
                """);
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().strip();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static String readNonBlank(String message) {
        while (true) {
            System.out.print(message);
            String value = scanner.nextLine().strip();
            if (!value.isBlank()) return value;
            System.out.println("Input cannot be blank. Try again.");
        }
    }

    private static void displayDoctors() {
        System.out.println("\n--------------- DOCTOR LIST ---------------");
        doctors.forEach(d -> System.out.printf(
                "ID: %d | Name: %s | Specialization: %s | Fee: Rs.%d%n",
                d.id(), d.name(), d.specialization(), d.fee()));
    }

    private static void searchDoctorBySpecialization() {
        String specialization = readNonBlank("Enter specialization: ");
        List<Doctor> matches = doctors.stream()
                .filter(d -> d.specialization().equalsIgnoreCase(specialization))
                .toList();

        if (matches.isEmpty()) {
            System.out.println("No doctor found for specialization: " + specialization);
        } else {
            matches.forEach(System.out::println);
        }

        Predicate<Doctor> feeAbove600 = d -> d.fee() > 600;
        Function<Doctor, String> doctorSummary =
                d -> d.name() + " - Rs." + d.fee();
        Consumer<String> printer = System.out::println;
        Supplier<List<Doctor>> expensiveDoctors =
                () -> doctors.stream().filter(feeAbove600).toList();

        System.out.println("\nDoctors with consultation fee above Rs.600:");
        expensiveDoctors.get().stream()
                .sorted(Comparator.comparingInt(Doctor::fee))
                .map(doctorSummary)
                .forEach(printer);
    }

    private static void searchPatientById() {
        int id = readInt("Enter Patient ID: ");
        Optional<Patient> patient = Optional.ofNullable(patients.get(id));
        patient.ifPresentOrElse(
                p -> System.out.printf("Patient ID: %d | Name: %s | Age: %d%n",
                        p.id(), p.name(), p.age()),
                () -> System.out.println("Patient not found.")
        );
    }

    private static AppointmentAction readBookingAction() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        int patientId = readInt("Enter Patient ID: ");
        int doctorId = readInt("Enter Doctor ID: ");

        LocalDate date;
        LocalTime time;
        try {
            date = LocalDate.parse(readNonBlank("Enter Date (yyyy-MM-dd): "));
            time = LocalTime.parse(readNonBlank("Enter Time (HH:mm): "));
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date or time format. Example: 2026-12-10 and 10:30");
            return null;
        }
        return new BookAction(patientId, doctorId, date, time);
    }

    private static AppointmentAction readCancellationAction() {
        int appointmentId = readInt("Enter Appointment ID to cancel: ");
        return new CancelAction(appointmentId);
    }

    // Pattern matching with instanceof processes the sealed action types.
    private static void handleAction(AppointmentAction action) {
        if (action == null) return;
        if (action instanceof BookAction book) {
            bookAppointment(book);
        } else if (action instanceof CancelAction cancel) {
            cancelAppointment(cancel.appointmentId());
        }
    }

    private static void bookAppointment(BookAction request) {
        Optional<Patient> patientOpt = Optional.ofNullable(patients.get(request.patientId()));
        Optional<Doctor> doctorOpt = doctors.stream()
                .filter(d -> d.id() == request.doctorId()).findFirst();

        if (patientOpt.isEmpty()) {
            System.out.println("Invalid Patient ID. Patient not found.");
            return;
        }
        if (doctorOpt.isEmpty()) {
            System.out.println("Invalid Doctor ID. Doctor not found.");
            return;
        }
        if (request.date().isBefore(LocalDate.now())) {
            System.out.println("Cannot book an appointment in the past.");
            return;
        }

        Doctor doctor = doctorOpt.get();
        boolean duplicate = appointments.stream().anyMatch(a ->
                a.doctor().id() == doctor.id()
                        && a.date().equals(request.date())
                        && a.time().equals(request.time())
                        && a.status() == Status.BOOKED);

        if (duplicate) {
            System.out.println("This doctor already has a booked appointment at that date and time.");
            return;
        }

        Appointment appointment = new Appointment(
                nextAppointmentId++, patientOpt.get(), doctor,
                request.date(), request.time(), doctor.fee(), Status.BOOKED);
        appointments.add(appointment);

        System.out.println("\n========== CONFIRMATION ==========");
        printAppointment(appointment);
        System.out.println("Appointment booked successfully!");
    }

    private static void printAppointment(Appointment a) {
        System.out.printf("""
                Appointment ID : %d
                Patient Name   : %s
                Doctor Name    : %s
                Appointment    : %s
                Time           : %s
                Consultation Fee: Rs.%d
                Status         : %s
                %n""",
                a.id(), a.patient().name(), a.doctor().name(),
                a.date().format(DATE_FORMAT),
                a.time().format(TIME_FORMAT),
                a.fee(), a.status());
    }

    private static void displayAllAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments available.");
            return;
        }
        appointments.stream()
                .sorted(Comparator.comparing(Appointment::date)
                        .thenComparing(Appointment::time))
                .forEach(Main::printAppointment);
    }

    private static void searchAppointmentById() {
        int id = readInt("Enter Appointment ID: ");
        Optional<Appointment> appointment = appointments.stream()
                .filter(a -> a.id() == id).findFirst();
        appointment.ifPresentOrElse(
                Main::printAppointment,
                () -> System.out.println("Appointment not found.")
        );
    }

    private static void cancelAppointment(int appointmentId) {
        OptionalInt index = java.util.stream.IntStream.range(0, appointments.size())
                .filter(i -> appointments.get(i).id() == appointmentId)
                .filter(i -> appointments.get(i).status() == Status.BOOKED)
                .findFirst();

        if (index.isEmpty()) {
            System.out.println("Booked appointment not found. It may not exist or may already be cancelled.");
            return;
        }

        Appointment old = appointments.get(index.getAsInt());
        Appointment cancelled = old.withStatus(Status.CANCELLED);
        appointments.set(index.getAsInt(), cancelled);
        System.out.println("Appointment cancelled successfully.");
        printAppointment(cancelled);
    }

    private static void displayTodaysAppointments() {
        List<Appointment> todays = appointments.stream()
                .filter(a -> a.date().equals(LocalDate.now()))
                .toList();
        if (todays.isEmpty()) {
            System.out.println("No appointments scheduled for today (" + LocalDate.now() + ").");
        } else {
            todays.forEach(Main::printAppointment);
        }
    }

    private static long totalRevenue() {
        return appointments.stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToLong(Appointment::fee)
                .sum();
    }

    private static Map<String, Long> appointmentsByDoctor() {
        return appointments.stream().collect(Collectors.groupingBy(
                a -> a.doctor().name(), TreeMap::new, Collectors.counting()));
    }

    private static String statisticsReport() {
        long total = appointments.size();
        long booked = appointments.stream().filter(a -> a.status() == Status.BOOKED).count();
        long cancelled = appointments.stream().filter(a -> a.status() == Status.CANCELLED).count();

        String highestDoctor = appointmentsByDoctor().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + " appointments)")
                .orElse("No appointments yet");

        StringBuilder byDoctor = new StringBuilder();
        Map<String, Long> counts = appointmentsByDoctor();
        if (counts.isEmpty()) {
            byDoctor.append("No appointments yet.");
        } else {
            counts.forEach((name, count) ->
                    byDoctor.append(String.format("%s : %d%n", name, count)));
        }

        return """
                ========== HOSPITAL REPORT ==========
                Total Appointments : %d
                Booked Appointments: %d
                Cancelled Appointments: %d
                Doctor with Highest Appointments: %s

                Doctor Wise Appointments:
                %s
                """.formatted(total, booked, cancelled, highestDoctor, byDoctor);
    }

    private static void generateHospitalReport() {
        // Callable and Future are used to calculate the statistics report.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Callable<String> reportTask = Main::statisticsReport;
            Future<String> futureReport = executor.submit(reportTask);
            String report = futureReport.get();
            System.out.println(report);
            System.out.println("Total Revenue from BOOKED appointments: Rs." + totalRevenue());
            System.out.println("Report Generated Successfully!");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Report generation was interrupted.");
        } catch (ExecutionException e) {
            System.out.println("Could not generate report: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
    }

    private static void generateAsyncReport() {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<String> statsFuture =
                    CompletableFuture.supplyAsync(Main::statisticsReport, executor)
                            .thenApply(report -> "ASYNC APPOINTMENT STATISTICS\n" + report);

            CompletableFuture<Long> revenueFuture =
                    CompletableFuture.supplyAsync(Main::totalRevenue, executor);

            CompletableFuture<Void> combined = statsFuture.thenAccept(stats -> {
                try {
                    long revenue = revenueFuture.get();
                    System.out.println(stats);
                    System.out.println("Total Revenue from BOOKED appointments: Rs." + revenue);
                    System.out.println("Asynchronous report generated successfully!");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Async report interrupted.");
                } catch (ExecutionException e) {
                    System.out.println("Revenue calculation failed: " + e.getMessage());
                }
            });

            combined.join();
        } finally {
            executor.shutdown();
        }
    }
}
