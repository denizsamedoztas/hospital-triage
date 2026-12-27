package hospital.service;

import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.princeton.cs.algs4.MaxPQ;
import edu.princeton.cs.algs4.MergeX;
import edu.princeton.cs.algs4.Queue;
import hospital.model.ArrivalOrder;
import hospital.model.Patient;
import hospital.model.PatientStatus;

import java.util.Comparator;
import java.util.NoSuchElementException;

/** The state of one shift: the clock, the waiting line, all patient records and the treated log. */
public class HospitalSystem {
    private final SeparateChainingHashST<Integer, Patient> records =
            new SeparateChainingHashST<Integer, Patient>();                           // ID -> patient
    private final Queue<Patient> expected = new Queue<Patient>();                     // not arrived yet
    private final WaitingLine waiting = new PriorityLine();
    private final Queue<Patient> treated = new Queue<Patient>();                      // in treatment order
    private int clock = 0;
    private int highestId = 0;

    /** Starts an empty shift. */
    public HospitalSystem() { }

    /** Starts a shift with patients who arrive during the day (for example from a file). */
    public HospitalSystem(Patient[] patients) {
        Patient[] sorted = patients.clone();
        MergeX.sort(sorted, new ArrivalOrder());
        for (Patient patient : sorted) {
            store(patient);
            expected.enqueue(patient);
        }
        admitArrivals();
    }

    /** Registers a patient who walks in now. The system chooses the ID. */
    public Patient register(String name, int urgency, int treatmentMinutes) {
        Patient patient = new Patient(highestId + 1, name, urgency, clock, treatmentMinutes);
        store(patient);
        patient.markWaiting();
        waiting.add(patient);
        return patient;
    }

    /** Treats the most urgent waiting patient and moves the clock to the end of the treatment. */
    public Patient treatNext() {
        if (!hasPatientsLeft()) throw new NoSuchElementException("There are no patients left to treat");
        if (waiting.isEmpty()) advanceClock(expected.peek().getArrivalMinute() - clock);

        Patient patient = waiting.next();
        patient.markTreated(clock);
        treated.enqueue(patient);
        advanceClock(patient.getTreatmentMinutes());
        return patient;
    }

    public void advanceClock(int minutes) {
        if (minutes < 0) throw new IllegalArgumentException("Time cannot go backwards");
        clock += minutes;
        admitArrivals();
    }

    /** Returns the patient with this ID, or null if the ID is unknown. */
    public Patient find(int id) { return records.get(id); }

    public boolean hasPatientsLeft() { return !waiting.isEmpty() || !expected.isEmpty(); }
    public Iterable<Patient> waitingList() { return waiting; }
    public int waitingCount()  { return waiting.size(); }
    public int expectedCount() { return expected.size(); }
    public int treatedCount()  { return treated.size(); }
    public int now()           { return clock; }

    /** All patients of the shift in arrival order. */
    public Patient[] allPatients() {
        Patient[] all = new Patient[records.size()];
        int i = 0;
        for (int id : records.keys()) all[i++] = records.get(id);
        MergeX.sort(all, new ArrivalOrder());
        return all;
    }

    // ---- reports ----

    public WaitStatistics treatedStatistics() {
        WaitStatistics statistics = new WaitStatistics();
        for (Patient patient : treated) statistics.add(patient.getUrgency(), patient.waitingMinutes(clock));
        return statistics;
    }

    /** The k treated patients who waited longest. A MaxPQ avoids sorting the whole log. */
    public Patient[] longestWaits(int k) {
        MaxPQ<Patient> pq = new MaxPQ<Patient>(byWaitingTime());
        for (Patient patient : treated) pq.insert(patient);
        Patient[] top = new Patient[Math.min(k, pq.size())];
        for (int i = 0; i < top.length; i++) top[i] = pq.delMax();
        return top;
    }

    /** All treated patients sorted by waiting time, shortest first (algs4 merge sort). */
    public Patient[] treatedByWaitingTime() {
        Patient[] list = new Patient[treated.size()];
        int i = 0;
        for (Patient patient : treated) list[i++] = patient;
        MergeX.sort(list, byWaitingTime());
        return list;
    }

    // ---- helpers ----

    private Comparator<Patient> byWaitingTime() {
        return new Comparator<Patient>() {
            @Override
            public int compare(Patient a, Patient b) {
                return Integer.compare(a.waitingMinutes(clock), b.waitingMinutes(clock));
            }
        };
    }

    private void store(Patient patient) {
        if (records.contains(patient.getId()))
            throw new IllegalArgumentException("Duplicate patient ID: " + patient.getId());
        if (patient.getStatus() != PatientStatus.EXPECTED)
            throw new IllegalArgumentException("Patient already belongs to a shift: " + patient.getId());
        records.put(patient.getId(), patient);
        highestId = Math.max(highestId, patient.getId());
    }

    // everybody whose arrival time has been reached joins the waiting line
    private void admitArrivals() {
        while (!expected.isEmpty() && expected.peek().getArrivalMinute() <= clock) {
            Patient patient = expected.dequeue();
            patient.markWaiting();
            waiting.add(patient);
        }
    }
}
