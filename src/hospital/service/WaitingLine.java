package hospital.service;

import hospital.model.Patient;

/** A waiting line: the policy decides which waiting patient is treated next. */
public interface WaitingLine extends Iterable<Patient> {
    void add(Patient patient);

    /** Removes and returns the patient who is treated next. */
    Patient next();

    boolean isEmpty();

    int size();
}
