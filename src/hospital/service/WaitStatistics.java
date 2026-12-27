package hospital.service;

import hospital.model.Patient;

/** Collects waiting times and gives count, average and maximum per urgency level. */
public class WaitStatistics {
    // index = urgency level (1..5), index 0 = all patients together
    private final int[] count = new int[Patient.LEAST_URGENT + 1];
    private final long[] total = new long[Patient.LEAST_URGENT + 1];
    private final int[] max = new int[Patient.LEAST_URGENT + 1];

    public void add(int urgency, int waitingMinutes) {
        record(urgency, waitingMinutes);
        record(0, waitingMinutes);
    }

    private void record(int index, int waitingMinutes) {
        count[index]++;
        total[index] += waitingMinutes;
        max[index] = Math.max(max[index], waitingMinutes);
    }

    public int count(int urgency)      { return count[urgency]; }
    public int max(int urgency)        { return max[urgency]; }
    public double average(int urgency) { return count[urgency] == 0 ? 0 : (double) total[urgency] / count[urgency]; }

    public int countAll()      { return count(0); }
    public int maxAll()        { return max(0); }
    public double averageAll() { return average(0); }
}
