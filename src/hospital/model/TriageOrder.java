package hospital.model;

import java.util.Comparator;

/**
 * The triage rule: lower urgency number first, then earlier arrival.
 * If both are equal the smaller ID wins, so the order is always well defined.
 */
public class TriageOrder implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        if (a.getUrgency() != b.getUrgency())
            return Integer.compare(a.getUrgency(), b.getUrgency());
        if (a.getArrivalMinute() != b.getArrivalMinute())
            return Integer.compare(a.getArrivalMinute(), b.getArrivalMinute());
        return Integer.compare(a.getId(), b.getId());
    }
}
