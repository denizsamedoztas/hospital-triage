package hospital.data;

import hospital.model.Patient;

import java.io.IOException;
import java.util.Random;

/**
 * Creates simulated patients. All names are made up.
 * The same seed always gives the same patients, so the experiments can be repeated.
 */
public class PatientGenerator {
    private static final String[] FIRST = {
        "Ana", "Boris", "Clara", "David", "Elena", "Filip", "Gina", "Hugo", "Iva", "Jakob",
        "Lena", "Marko", "Nina", "Oscar", "Petra", "Robin", "Sara", "Tom", "Vera", "Zoran"
    };
    private static final String[] LAST = {
        "Adams", "Bauer", "Costa", "Dimov", "Evans", "Fischer", "Green", "Horvat", "Ivanov", "Jensen",
        "Keller", "Lopez", "Moreau", "Novak", "Olsen", "Petrov", "Rossi", "Silva", "Turner", "Weber"
    };

    // out of 100 patients: 5 critical, 15 very urgent, 35 urgent, 30 less urgent, 15 non-urgent
    private static final int[] PERCENT = { 0, 5, 15, 35, 30, 15 };
    // treatment takes MIN..MAX minutes, depending on the urgency level
    private static final int[] MIN_TREATMENT = { 0, 20, 15, 10, 5, 5 };
    private static final int[] MAX_TREATMENT = { 0, 40, 30, 20, 15, 10 };
    // minutes between two arrivals: 15 on average, while an average treatment takes about 14 minutes,
    // so the single doctor is busy almost all the time but can keep up
    private static final int MIN_GAP = 5;
    private static final int MAX_GAP = 25;

    public static Patient[] generate(int count, long seed) {
        if (count < 0) throw new IllegalArgumentException("Count must not be negative");
        Random random = new Random(seed);
        Patient[] patients = new Patient[count];
        int arrival = 0;
        for (int i = 0; i < count; i++) {
            String name = FIRST[random.nextInt(FIRST.length)] + " " + LAST[random.nextInt(LAST.length)];
            int urgency = randomUrgency(random);
            int treatment = between(random, MIN_TREATMENT[urgency], MAX_TREATMENT[urgency]);
            patients[i] = new Patient(i + 1, name, urgency, arrival, treatment);
            arrival += between(random, MIN_GAP, MAX_GAP);
        }
        return patients;
    }

    private static int randomUrgency(Random random) {
        int r = random.nextInt(100);
        int level = Patient.MOST_URGENT;
        while (r >= PERCENT[level]) {
            r -= PERCENT[level];
            level++;
        }
        return level;
    }

    private static int between(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /** Usage: PatientGenerator count seed fileName */
    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.out.println("Usage: PatientGenerator <count> <seed> <fileName>");
            return;
        }
        Patient[] patients = generate(Integer.parseInt(args[0]), Long.parseLong(args[1]));
        PatientFile.write(args[2], patients);
        System.out.println(patients.length + " patients written to " + args[2]);
    }
}
