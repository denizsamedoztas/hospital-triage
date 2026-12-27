package hospital.data;

import edu.princeton.cs.algs4.Queue;
import hospital.model.Patient;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;

/** Reads and writes patients as CSV lines: id,name,urgency,arrivalMinute,treatmentMinutes */
public class PatientFile {
    public static final String HEADER = "id,name,urgency,arrivalMinute,treatmentMinutes";

    public static Patient[] read(String fileName) throws IOException {
        Queue<Patient> patients = new Queue<Patient>();
        try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
            int lineNumber = 0;
            String line;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || line.trim().equals(HEADER)) continue;
                try {
                    patients.enqueue(parse(line));
                } catch (IllegalArgumentException e) {      // also covers NumberFormatException
                    throw new IllegalArgumentException("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        Patient[] result = new Patient[patients.size()];
        for (int i = 0; i < result.length; i++) result[i] = patients.dequeue();
        return result;
    }

    static Patient parse(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 5) throw new IllegalArgumentException("expected 5 fields but found " + parts.length);
        return new Patient(number(parts[0]), parts[1], number(parts[2]), number(parts[3]), number(parts[4]));
    }

    private static int number(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("not a whole number: '" + text.trim() + "'");
        }
    }

    public static void write(String fileName, Patient[] patients) throws IOException {
        try (PrintWriter out = new PrintWriter(fileName, "UTF-8")) {
            out.println(HEADER);
            for (Patient p : patients)
                out.println(p.getId() + "," + p.getName() + "," + p.getUrgency() + ","
                        + p.getArrivalMinute() + "," + p.getTreatmentMinutes());
        }
    }
}
