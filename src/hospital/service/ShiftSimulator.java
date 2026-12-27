package hospital.service;

import hospital.model.ArrivalOrder;
import hospital.model.Patient;

/**
 * Runs a whole shift with one doctor and measures how long every patient waits.
 * The same patients can be run with a PriorityLine and with a FifoLine to compare the two policies.
 * The patients themselves are not changed.
 */
public class ShiftSimulator {

    /** @param patients the patients of the shift, sorted by arrival time */
    public static WaitStatistics run(Patient[] patients, WaitingLine line) {
        checkSorted(patients);
        WaitStatistics statistics = new WaitStatistics();
        int clock = 0;
        int arrived = 0;    // patients[0..arrived-1] have already joined the line

        while (arrived < patients.length || !line.isEmpty()) {
            // nobody is waiting: the doctor is free until the next patient arrives
            if (line.isEmpty()) clock = Math.max(clock, patients[arrived].getArrivalMinute());

            while (arrived < patients.length && patients[arrived].getArrivalMinute() <= clock)
                line.add(patients[arrived++]);

            Patient patient = line.next();
            statistics.add(patient.getUrgency(), clock - patient.getArrivalMinute());
            clock += patient.getTreatmentMinutes();
        }
        return statistics;
    }

    private static void checkSorted(Patient[] patients) {
        ArrivalOrder order = new ArrivalOrder();
        for (int i = 1; i < patients.length; i++)
            if (order.compare(patients[i - 1], patients[i]) > 0)
                throw new IllegalArgumentException("Patients must be sorted by arrival time");
    }
}
