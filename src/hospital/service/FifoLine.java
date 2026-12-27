package hospital.service;

import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;

import java.util.Iterator;

/** Baseline policy: first come, first served, using the algs4 Queue. */
public class FifoLine implements WaitingLine {
    private final Queue<Patient> queue = new Queue<Patient>();

    @Override public void add(Patient patient)     { queue.enqueue(patient); }
    @Override public Patient next()                { return queue.dequeue(); }
    @Override public boolean isEmpty()             { return queue.isEmpty(); }
    @Override public int size()                    { return queue.size(); }
    @Override public Iterator<Patient> iterator()  { return queue.iterator(); }
}
