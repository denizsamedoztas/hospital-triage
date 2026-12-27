package hospital.model;

/**
 * One patient of the emergency department.
 * All times are minutes counted from the start of the shift.
 */
public class Patient {
    public static final int MOST_URGENT = 1;    // 1 = critical
    public static final int LEAST_URGENT = 5;   // 5 = non-urgent
    public static final int MAX_TREATMENT = 600;

    private final int id;
    private final String name;
    private final int urgency;
    private final int arrivalMinute;
    private final int treatmentMinutes;

    private PatientStatus status = PatientStatus.EXPECTED;
    private int treatmentStart = -1;            // -1 = not treated yet

    public Patient(int id, String name, int urgency, int arrivalMinute, int treatmentMinutes) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive: " + id);
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name must not be empty");
        if (urgency < MOST_URGENT || urgency > LEAST_URGENT)
            throw new IllegalArgumentException("Urgency must be between 1 and 5: " + urgency);
        if (arrivalMinute < 0) throw new IllegalArgumentException("Arrival time must not be negative: " + arrivalMinute);
        if (treatmentMinutes < 1 || treatmentMinutes > MAX_TREATMENT)
            throw new IllegalArgumentException("Treatment time must be between 1 and " + MAX_TREATMENT + ": " + treatmentMinutes);

        this.id = id;
        this.name = name.trim();
        this.urgency = urgency;
        this.arrivalMinute = arrivalMinute;
        this.treatmentMinutes = treatmentMinutes;
    }

    public int getId()               { return id; }
    public String getName()          { return name; }
    public int getUrgency()          { return urgency; }
    public int getArrivalMinute()    { return arrivalMinute; }
    public int getTreatmentMinutes() { return treatmentMinutes; }
    public PatientStatus getStatus() { return status; }

    /** The patient has arrived and joins the waiting line. */
    public void markWaiting() {
        status = PatientStatus.WAITING;
    }

    /** The doctor starts treating the patient at the given minute. */
    public void markTreated(int startMinute) {
        if (startMinute < arrivalMinute) throw new IllegalArgumentException("Cannot be treated before arrival");
        treatmentStart = startMinute;
        status = PatientStatus.TREATED;
    }

    /** Minutes waited so far, or the final waiting time if the patient was already treated. */
    public int waitingMinutes(int now) {
        if (status == PatientStatus.TREATED) return treatmentStart - arrivalMinute;
        return Math.max(0, now - arrivalMinute);
    }

    @Override
    public String toString() {
        return String.format("#%-4d %-20s urgency %d  arrived %4d min", id, name, urgency, arrivalMinute);
    }
}
