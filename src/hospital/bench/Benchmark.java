package hospital.bench;

import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.Queue;
import hospital.data.PatientGenerator;
import hospital.ds.TriageHeap;
import hospital.model.Patient;
import hospital.model.TriageOrder;
import hospital.service.FifoLine;
import hospital.service.PriorityLine;
import hospital.service.ShiftSimulator;
import hospital.service.WaitStatistics;
import hospital.ui.HospitalApp;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Locale;

/**
 * Performance experiments.
 * 1. Time to insert N patients and then remove them all, for our heap, the algs4 MinPQ and the algs4 Queue.
 * 2. Waiting times under the two policies for shifts of different sizes.
 * The results are printed and also saved in the results folder.
 */
public class Benchmark {
    private static final int[] SIZES = { 1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000, 256000 };
    private static final int[] SHIFT_SIZES = { 100, 500, 2000 };
    private static final int REPEATS = 15;      // the median of 15 runs is reported
    private static final long SEED = 2026;

    // the last removed patients are stored here, so that Java cannot skip the work as unused
    private static Patient last;

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.US);
        measureOperations();
        comparePolicies();
    }

    private static void measureOperations() throws IOException {
        Patient[] warmUp = PatientGenerator.generate(20000, SEED);
        for (int i = 0; i < 30; i++) { timeHeap(warmUp); timeMinPQ(warmUp); timeQueue(warmUp); }

        System.out.println("Median time in nanoseconds per operation (" + REPEATS + " runs)");
        System.out.println("              TriageHeap (own)     MinPQ (algs4)      Queue (algs4)");
        System.out.println("      N       insert   delMin     insert   delMin    enqueue  dequeue");
        try (PrintWriter out = new PrintWriter("results/operations.csv", "UTF-8")) {
            out.println("n,heapInsertNs,heapDelMinNs,minpqInsertNs,minpqDelMinNs,enqueueNs,dequeueNs");
            for (int n : SIZES) {
                Patient[] patients = PatientGenerator.generate(n, SEED);
                double[][] times = new double[6][REPEATS];
                for (int r = 0; r < REPEATS; r++) {
                    long[] heap = timeHeap(patients);
                    long[] minPQ = timeMinPQ(patients);
                    long[] queue = timeQueue(patients);
                    long[] all = { heap[0], heap[1], minPQ[0], minPQ[1], queue[0], queue[1] };
                    for (int i = 0; i < 6; i++) times[i][r] = (double) all[i] / n;
                }
                double[] m = new double[6];
                for (int i = 0; i < 6; i++) m[i] = median(times[i]);
                System.out.printf("%7d     %8.1f %8.1f   %8.1f %8.1f   %8.1f %8.1f%n", n, m[0], m[1], m[2], m[3], m[4], m[5]);
                out.println(n + "," + m[0] + "," + m[1] + "," + m[2] + "," + m[3] + "," + m[4] + "," + m[5]);
            }
        }
    }

    // each method returns { insert time, remove time } for all patients together

    private static long[] timeHeap(Patient[] patients) {
        TriageHeap<Patient> heap = new TriageHeap<Patient>(new TriageOrder());
        long start = System.nanoTime();
        for (Patient patient : patients) heap.insert(patient);
        long middle = System.nanoTime();
        while (!heap.isEmpty()) last = heap.delMin();
        return new long[] { middle - start, System.nanoTime() - middle };
    }

    private static long[] timeMinPQ(Patient[] patients) {
        MinPQ<Patient> pq = new MinPQ<Patient>(new TriageOrder());
        long start = System.nanoTime();
        for (Patient patient : patients) pq.insert(patient);
        long middle = System.nanoTime();
        while (!pq.isEmpty()) last = pq.delMin();
        return new long[] { middle - start, System.nanoTime() - middle };
    }

    private static long[] timeQueue(Patient[] patients) {
        Queue<Patient> queue = new Queue<Patient>();
        long start = System.nanoTime();
        for (Patient patient : patients) queue.enqueue(patient);
        long middle = System.nanoTime();
        while (!queue.isEmpty()) last = queue.dequeue();
        return new long[] { middle - start, System.nanoTime() - middle };
    }

    private static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    private static void comparePolicies() throws IOException {
        try (PrintWriter out = new PrintWriter("results/policies.csv", "UTF-8")) {
            out.println("patients,urgency,count,priorityAverage,priorityMax,fifoAverage,fifoMax");
            for (int size : SHIFT_SIZES) {
                Patient[] patients = PatientGenerator.generate(size, SEED);
                WaitStatistics priority = ShiftSimulator.run(patients, new PriorityLine());
                WaitStatistics fifo = ShiftSimulator.run(patients, new FifoLine());
                System.out.println();
                HospitalApp.printComparison(priority, fifo);
                for (int u = Patient.MOST_URGENT; u <= Patient.LEAST_URGENT; u++)
                    out.println(size + "," + u + "," + priority.count(u) + "," + priority.average(u) + ","
                            + priority.max(u) + "," + fifo.average(u) + "," + fifo.max(u));
            }
        }
    }
}
