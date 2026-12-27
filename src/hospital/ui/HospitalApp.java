package hospital.ui;

import hospital.data.PatientFile;
import hospital.model.Patient;
import hospital.model.PatientStatus;
import hospital.service.FifoLine;
import hospital.service.HospitalSystem;
import hospital.service.PriorityLine;
import hospital.service.ShiftSimulator;
import hospital.service.WaitStatistics;

import java.io.IOException;
import java.util.Locale;
import java.util.Scanner;

/** Console menu of the hospital triage system. */
public class HospitalApp {
    private static final String DEFAULT_FILE = "data/patients.csv";

    private final Scanner in = new Scanner(System.in);
    private HospitalSystem hospital = new HospitalSystem();

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);       // decimal point instead of comma on every computer
        new HospitalApp().run();
    }

    private void run() {
        System.out.println("=== Hospital Patient Priority Management System ===");
        while (true) {
            printMenu();
            String choice = readLine("Choose: ");
            if (choice == null || choice.equals("0")) break;
            try {
                handle(choice);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Clock: " + hospital.now() + " min | waiting: " + hospital.waitingCount()
                + " | still to arrive: " + hospital.expectedCount() + " | treated: " + hospital.treatedCount());
        System.out.println(" 1  Load patients from file (starts a new shift)");
        System.out.println(" 2  Register new patient");
        System.out.println(" 3  Treat next patient");
        System.out.println(" 4  Show waiting list");
        System.out.println(" 5  Find patient by ID");
        System.out.println(" 6  Advance clock");
        System.out.println(" 7  Treat all remaining patients");
        System.out.println(" 8  Shift report");
        System.out.println(" 9  Compare priority queue with FIFO queue");
        System.out.println(" 0  Exit");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1": loadFile();       break;
            case "2": register();       break;
            case "3": treatNext();      break;
            case "4": showWaiting();    break;
            case "5": findPatient();    break;
            case "6": advanceClock();   break;
            case "7": treatAll();       break;
            case "8": showReport();     break;
            case "9": comparePolicies(); break;
            default:  System.out.println("Unknown option: " + choice);
        }
    }

    private void loadFile() {
        String fileName = readLine("File name (Enter = " + DEFAULT_FILE + "): ");
        if (fileName == null) return;
        if (fileName.isEmpty()) fileName = DEFAULT_FILE;
        try {
            hospital = new HospitalSystem(PatientFile.read(fileName));
            System.out.println("Loaded " + hospital.allPatients().length + " patients. A new shift has started.");
        } catch (IOException e) {
            System.out.println("Cannot read the file: " + fileName);
        }
    }

    private void register() {
        String name = readLine("Name: ");
        int urgency = readInt("Urgency (1 = critical ... 5 = non-urgent): ");
        int minutes = readInt("Expected treatment time in minutes: ");
        System.out.println("Registered: " + hospital.register(name, urgency, minutes));
    }

    private void treatNext() {
        if (!hospital.hasPatientsLeft()) {
            System.out.println("There are no patients left to treat.");
            return;
        }
        Patient patient = hospital.treatNext();
        System.out.println("Treated: " + patient + "  waited " + patient.waitingMinutes(hospital.now()) + " min");
    }

    private void showWaiting() {
        if (hospital.waitingCount() == 0) {
            System.out.println("Nobody is waiting.");
            return;
        }
        System.out.println("Waiting list in priority order:");
        int position = 1;
        for (Patient patient : hospital.waitingList())
            System.out.printf("%3d. %s  waiting %d min%n", position++, patient, patient.waitingMinutes(hospital.now()));
    }

    private void findPatient() {
        int id = readInt("Patient ID: ");
        Patient patient = hospital.find(id);
        if (patient == null) {
            System.out.println("No patient with ID " + id);
            return;
        }
        System.out.println(patient + "  status " + patient.getStatus());
        if (patient.getStatus() != PatientStatus.EXPECTED)
            System.out.println("Waiting time: " + patient.waitingMinutes(hospital.now()) + " min");
    }

    private void advanceClock() {
        int minutes = readInt("Minutes to advance (0 to 1440): ");
        if (minutes > 1440) throw new IllegalArgumentException("Advance at most 1440 minutes (one day) at a time");
        hospital.advanceClock(minutes);
        System.out.println("The clock is now at " + hospital.now() + " min.");
    }

    private void treatAll() {
        int count = 0;
        while (hospital.hasPatientsLeft()) {
            hospital.treatNext();
            count++;
        }
        System.out.println("Treated " + count + " patients.");
    }

    private void showReport() {
        if (hospital.treatedCount() == 0) {
            System.out.println("No patient has been treated yet.");
            return;
        }
        WaitStatistics s = hospital.treatedStatistics();
        System.out.println("Treated patients: " + s.countAll());
        System.out.println("Urgency  Patients  Average wait  Longest wait");
        for (int u = Patient.MOST_URGENT; u <= Patient.LEAST_URGENT; u++)
            System.out.printf("%7d  %8d  %12.1f  %12d%n", u, s.count(u), s.average(u), s.max(u));
        System.out.printf("%7s  %8d  %12.1f  %12d%n", "all", s.countAll(), s.averageAll(), s.maxAll());

        System.out.println("Longest waits:");
        for (Patient patient : hospital.longestWaits(5))
            System.out.println("  " + patient + "  waited " + patient.waitingMinutes(hospital.now()) + " min");

        Patient[] sorted = hospital.treatedByWaitingTime();
        System.out.println("Median wait: " + sorted[sorted.length / 2].waitingMinutes(hospital.now()) + " min");
    }

    private void comparePolicies() {
        Patient[] patients = hospital.allPatients();
        if (patients.length == 0) {
            System.out.println("Load or register patients first.");
            return;
        }
        printComparison(ShiftSimulator.run(patients, new PriorityLine()), ShiftSimulator.run(patients, new FifoLine()));
    }

    /** Prints the waiting times of the two policies side by side. */
    public static void printComparison(WaitStatistics priority, WaitStatistics fifo) {
        System.out.println("Waiting times in minutes for the same " + priority.countAll() + " patients:");
        System.out.println("                    Priority queue        FIFO queue");
        System.out.println("Urgency  Patients   average  longest   average  longest");
        for (int u = Patient.MOST_URGENT; u <= Patient.LEAST_URGENT; u++)
            System.out.printf("%7d  %8d  %8.1f %8d  %8.1f %8d%n", u, priority.count(u),
                    priority.average(u), priority.max(u), fifo.average(u), fifo.max(u));
        System.out.printf("%7s  %8d  %8.1f %8d  %8.1f %8d%n", "all", priority.countAll(),
                priority.averageAll(), priority.maxAll(), fifo.averageAll(), fifo.maxAll());
    }

    // ---- input helpers ----

    // returns null when the input has ended
    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (text == null) throw new IllegalArgumentException("the input has ended");
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
