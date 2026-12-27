package hospital;

import edu.princeton.cs.algs4.MinPQ;
import hospital.data.PatientFile;
import hospital.data.PatientGenerator;
import hospital.ds.TriageHeap;
import hospital.model.Patient;
import hospital.model.PatientStatus;
import hospital.model.TriageOrder;
import hospital.service.FifoLine;
import hospital.service.HospitalSystem;
import hospital.service.PriorityLine;
import hospital.service.ShiftSimulator;
import hospital.service.WaitStatistics;

import java.io.File;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Random;

/** All tests of the project. Run the main method: every test prints PASS or FAIL. */
public class AllTests {
    private static int failed = 0;

    private interface Test { void run() throws Exception; }

    public static void main(String[] args) {
        test("01 heap returns items in sorted order",             AllTests::heapSorts);
        test("02 heap agrees with algs4 MinPQ (random mix)",      AllTests::heapMatchesMinPQ);
        test("03 empty heap throws an exception",                 AllTests::emptyHeap);
        test("04 iterating does not change the heap",             AllTests::heapIterator);
        test("05 same urgency: earlier arrival goes first",       AllTests::tieIsBrokenByArrival);
        test("06 most urgent patient is treated first",           AllTests::urgentFirst);
        test("07 invalid patient data is rejected",               AllTests::invalidPatient);
        test("08 duplicate patient ID is rejected",               AllTests::duplicateId);
        test("09 unknown ID and empty hospital",                  AllTests::unknownIdAndEmptyHospital);
        test("10 status and waiting time of a patient",           AllTests::statusAndWaitingTime);
        test("11 simulation matches a hand calculation",          AllTests::simulationByHand);
        test("12 both policies treat everybody (0 to 5000)",      AllTests::simulationSizes);
        test("13 menu system and simulator agree",                AllTests::systemMatchesSimulator);
        test("14 longest waits and sorted report",                AllTests::reports);
        test("15 file: write, read back, reject a broken line",   AllTests::files);

        System.out.println(failed == 0 ? "ALL TESTS PASSED" : failed + " TEST(S) FAILED");
        if (failed > 0) System.exit(1);
    }

    // ---- heap ----

    private static void heapSorts() {
        TriageHeap<Integer> heap = new TriageHeap<Integer>(Comparator.<Integer>naturalOrder());
        int[] input = { 5, 3, 9, 1, 5, 7, 2, 8, 3, 6 };
        int[] sorted = { 1, 2, 3, 3, 5, 5, 6, 7, 8, 9 };
        for (int x : input) heap.insert(x);
        for (int x : sorted) equal(x, heap.delMin());
        equal(true, heap.isEmpty());
    }

    private static void heapMatchesMinPQ() {
        TriageHeap<Patient> heap = new TriageHeap<Patient>(new TriageOrder());
        MinPQ<Patient> pq = new MinPQ<Patient>(new TriageOrder());
        Random random = new Random(1);
        for (Patient patient : PatientGenerator.generate(20000, 1)) {
            heap.insert(patient);
            pq.insert(patient);
            while (!pq.isEmpty() && random.nextInt(100) < 45) equal(pq.delMin(), heap.delMin());
            equal(pq.size(), heap.size());
        }
        while (!pq.isEmpty()) equal(pq.delMin(), heap.delMin());
        equal(true, heap.isEmpty());
    }

    private static void emptyHeap() {
        TriageHeap<Integer> heap = new TriageHeap<Integer>(Comparator.<Integer>naturalOrder());
        fails(NoSuchElementException.class, () -> heap.delMin());
        fails(NoSuchElementException.class, () -> heap.min());
        fails(IllegalArgumentException.class, () -> heap.insert(null));
    }

    private static void heapIterator() {
        TriageHeap<Integer> heap = new TriageHeap<Integer>(Comparator.<Integer>naturalOrder());
        for (int x : new int[] { 4, 2, 3, 1 }) heap.insert(x);
        int expected = 1;
        for (int x : heap) equal(expected++, x);
        equal(5, expected);
        equal(4, heap.size());
        equal(1, heap.min());
    }

    // ---- triage rule and hospital ----

    private static void tieIsBrokenByArrival() {
        HospitalSystem hospital = new HospitalSystem(new Patient[] {
            new Patient(1, "Late", 3, 5, 10), new Patient(2, "Early", 3, 2, 10)
        });
        hospital.advanceClock(5);
        equal("Early", hospital.treatNext().getName());
        equal("Late", hospital.treatNext().getName());
    }

    private static void urgentFirst() {
        HospitalSystem hospital = new HospitalSystem();
        hospital.register("Ankle", 5, 10);
        hospital.register("Fever", 3, 10);
        hospital.register("Chest pain", 1, 10);
        equal("Chest pain", hospital.treatNext().getName());
        equal("Fever", hospital.treatNext().getName());
        equal("Ankle", hospital.treatNext().getName());
        equal(false, hospital.hasPatientsLeft());
    }

    private static void invalidPatient() {
        fails(IllegalArgumentException.class, () -> new Patient(1, "A", 0, 0, 5));
        fails(IllegalArgumentException.class, () -> new Patient(1, "A", 6, 0, 5));
        fails(IllegalArgumentException.class, () -> new Patient(1, "  ", 3, 0, 5));
        fails(IllegalArgumentException.class, () -> new Patient(1, "A", 3, -1, 5));
        fails(IllegalArgumentException.class, () -> new Patient(1, "A", 3, 0, 0));
        fails(IllegalArgumentException.class, () -> new Patient(0, "A", 3, 0, 5));
    }

    private static void duplicateId() {
        fails(IllegalArgumentException.class, () -> new HospitalSystem(new Patient[] {
            new Patient(7, "A", 1, 0, 5), new Patient(7, "B", 2, 1, 5)
        }));
    }

    private static void unknownIdAndEmptyHospital() {
        HospitalSystem hospital = new HospitalSystem();
        equal(null, hospital.find(99));
        equal(0, hospital.longestWaits(5).length);
        fails(NoSuchElementException.class, () -> hospital.treatNext());
        fails(IllegalArgumentException.class, () -> hospital.advanceClock(-1));
    }

    private static void statusAndWaitingTime() {
        HospitalSystem hospital = new HospitalSystem(new Patient[] { new Patient(1, "A", 2, 10, 5) });
        equal(PatientStatus.EXPECTED, hospital.find(1).getStatus());
        hospital.advanceClock(25);
        equal(PatientStatus.WAITING, hospital.find(1).getStatus());
        equal(15, hospital.find(1).waitingMinutes(hospital.now()));
        hospital.treatNext();
        equal(PatientStatus.TREATED, hospital.find(1).getStatus());
        equal(30, hospital.now());
        equal(15, hospital.find(1).waitingMinutes(hospital.now()));     // does not grow after the treatment
    }

    // ---- simulation ----

    // A (urgency 4) is treated 0-10. B (urgency 5) arrives at 1, C (urgency 1) arrives at 2.
    // Priority: C starts at 10 (waits 8), B starts at 30 (waits 29).
    // FIFO:     B starts at 10 (waits 9), C starts at 15 (waits 13).
    private static void simulationByHand() {
        Patient[] patients = {
            new Patient(1, "A", 4, 0, 10), new Patient(2, "B", 5, 1, 5), new Patient(3, "C", 1, 2, 20)
        };
        WaitStatistics priority = ShiftSimulator.run(patients, new PriorityLine());
        WaitStatistics fifo = ShiftSimulator.run(patients, new FifoLine());
        equal(8, priority.max(1));
        equal(29, priority.max(5));
        equal(0, priority.max(4));
        equal(13, fifo.max(1));
        equal(9, fifo.max(5));
        equal(0, fifo.max(4));
    }

    private static void simulationSizes() {
        for (int size : new int[] { 0, 1, 10, 100, 1000, 5000 }) {
            Patient[] patients = PatientGenerator.generate(size, 3);
            WaitStatistics priority = ShiftSimulator.run(patients, new PriorityLine());
            WaitStatistics fifo = ShiftSimulator.run(patients, new FifoLine());
            equal(size, priority.countAll());
            equal(size, fifo.countAll());
            for (int u = 1; u <= 5; u++) equal(fifo.count(u), priority.count(u));
            if (size >= 100) equal(true, priority.average(1) < fifo.average(1));
        }
    }

    private static void systemMatchesSimulator() {
        Patient[] patients = PatientGenerator.generate(300, 4);
        WaitStatistics simulated = ShiftSimulator.run(patients, new PriorityLine());
        HospitalSystem hospital = new HospitalSystem(patients);
        while (hospital.hasPatientsLeft()) hospital.treatNext();
        WaitStatistics real = hospital.treatedStatistics();
        for (int u = 1; u <= 5; u++) {
            equal(simulated.count(u), real.count(u));
            equal(simulated.max(u), real.max(u));
            equal(simulated.average(u), real.average(u));
        }
    }

    private static void reports() {
        HospitalSystem hospital = new HospitalSystem(PatientGenerator.generate(200, 5));
        while (hospital.hasPatientsLeft()) hospital.treatNext();
        Patient[] sorted = hospital.treatedByWaitingTime();
        equal(200, sorted.length);
        for (int i = 1; i < sorted.length; i++)
            equal(true, sorted[i - 1].waitingMinutes(0) <= sorted[i].waitingMinutes(0));
        Patient[] top = hospital.longestWaits(3);
        equal(3, top.length);
        for (int i = 0; i < 3; i++)
            equal(sorted[199 - i].waitingMinutes(0), top[i].waitingMinutes(0));
    }

    // ---- files ----

    private static void files() throws Exception {
        File file = File.createTempFile("patients", ".csv");
        try {
            Patient[] patients = PatientGenerator.generate(50, 6);
            PatientFile.write(file.getPath(), patients);
            Patient[] copy = PatientFile.read(file.getPath());
            equal(50, copy.length);
            for (int i = 0; i < 50; i++) {
                equal(patients[i].toString(), copy[i].toString());
                equal(patients[i].getTreatmentMinutes(), copy[i].getTreatmentMinutes());
            }
            try (PrintWriter out = new PrintWriter(file, "UTF-8")) { out.println("1,Ana,high,0,5"); }
            fails(IllegalArgumentException.class, () -> PatientFile.read(file.getPath()));
            try (PrintWriter out = new PrintWriter(file, "UTF-8")) { out.println("1,Ana,2"); }
            fails(IllegalArgumentException.class, () -> PatientFile.read(file.getPath()));
        } finally {
            file.delete();
        }
    }

    // ---- small test helpers ----

    private static void test(String name, Test test) {
        try {
            test.run();
            System.out.println("PASS  " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL  " + name + "  -> " + e);
        }
    }

    private static void equal(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual))
            throw new AssertionError("expected " + expected + " but was " + actual);
    }

    private static void fails(Class<? extends Exception> type, Test code) {
        try {
            code.run();
        } catch (Exception e) {
            if (type.isInstance(e)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
