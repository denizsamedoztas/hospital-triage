package hospital.model;

/** Where a patient currently is in the shift. */
public enum PatientStatus {
    EXPECTED,   // loaded from the file, but the arrival time has not been reached yet
    WAITING,    // in the waiting line
    TREATED     // already seen by the doctor
}
