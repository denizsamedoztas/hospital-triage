package hospital.model;

import java.util.Comparator;

/** Orders patients by arrival time; patients arriving in the same minute are ordered by ID. */
public class ArrivalOrder implements Comparator<Patient> {
    @Override
    public int compare(Patient a, Patient b) {
        if (a.getArrivalMinute() != b.getArrivalMinute())
            return Integer.compare(a.getArrivalMinute(), b.getArrivalMinute());
        return Integer.compare(a.getId(), b.getId());
    }
}
