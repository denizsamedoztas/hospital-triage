package hospital.service;

import hospital.ds.TriageHeap;
import hospital.model.Patient;
import hospital.model.TriageOrder;

import java.util.Iterator;

/** Triage policy: the most urgent patient first, using our own binary heap. */
public class PriorityLine implements WaitingLine {
    private final TriageHeap<Patient> heap = new TriageHeap<Patient>(new TriageOrder());

    @Override public void add(Patient patient)     { heap.insert(patient); }
    @Override public Patient next()                { return heap.delMin(); }
    @Override public boolean isEmpty()             { return heap.isEmpty(); }
    @Override public int size()                    { return heap.size(); }
    @Override public Iterator<Patient> iterator()  { return heap.iterator(); }
}
