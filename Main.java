import java.util.*;

public class Main {

    // ---------- Models ----------
    static class Patient {
        String id, name; int age; int severity; long arrival;
        List<String> visits = new ArrayList<>();          // ArrayList: visit history
        Patient(String id, String name, int age) { this.id = id; this.name = name; this.age = age; }
        public String toString() { return id + " | " + name + " | Age " + age; }
    }

    static class Doctor {
        String id, name, speciality;
        Doctor(String id, String name, String sp) { this.id = id; this.name = name; this.speciality = sp; }
        public String toString() { return id + " | Dr. " + name + " (" + speciality + ")"; }
    }

    // ---------- Collections ----------
    static Map<String, Patient> patients = new HashMap<>();                 // id -> Patient
    static Set<String> patientIds = new TreeSet<>();                        // unique + sorted IDs
    static Map<String, Doctor> doctors = new HashMap<>();                   // id -> Doctor
    static Map<String, List<String>> bySpeciality = new HashMap<>();        // speciality -> doctor ids
    static Map<String, String> appointments = new TreeMap<>();              // "doctorId@slot" -> patientId
    static PriorityQueue<Patient> triage = new PriorityQueue<>((a, b) ->    // higher severity first,
            a.severity != b.severity ? b.severity - a.severity              // then earlier arrival
                                     : Long.compare(a.arrival, b.arrival));
    static LinkedList<String> eventLog = new LinkedList<>();                // LinkedList: live event feed
    static long clock = 0;
    static Scanner sc;

    static void log(String msg) {
        eventLog.addLast(msg);
        if (eventLog.size() > 20) eventLog.removeFirst();                   // keep last 20 events
    }

    // ---------- Operations ----------
    static void addDoctor(String id, String name, String sp) {
        if (doctors.containsKey(id)) { System.out.println("Doctor ID already exists."); return; }
        doctors.put(id, new Doctor(id, name, sp));
        bySpeciality.computeIfAbsent(sp.toLowerCase(), k -> new ArrayList<>()).add(id);
        log("Doctor added: " + name);
        System.out.println("Doctor added.");
    }

    static void registerPatient(String id, String name, int age) {
        if (!patientIds.add(id)) { System.out.println("Duplicate patient ID rejected."); return; }
        patients.put(id, new Patient(id, name, age));
        log("Patient registered: " + name);
        System.out.println("Patient registered.");
    }

    static void triagePatient(String id, int severity) {
        Patient p = patients.get(id);
        if (p == null) { System.out.println("Patient not found."); return; }
        if (severity < 1 || severity > 5) { System.out.println("Severity must be 1-5."); return; }
        triage.remove(p);                                                   // remove + reinsert on re-score
        p.severity = severity; p.arrival = ++clock;
        triage.offer(p);
        log("Triaged " + p.name + " severity " + severity);
        System.out.println("Added to triage queue.");
    }

    static void treatNext() {
        Patient p = triage.poll();
        if (p == null) { System.out.println("No patients waiting."); return; }
        p.visits.add("Visit #" + (p.visits.size() + 1) + " (severity " + p.severity + ")");
        log("Treating " + p.name);
        System.out.println("Now treating: " + p.name + " (severity " + p.severity + ")");
    }

    static void book(String doctorId, String slot, String patientId) {
        if (!doctors.containsKey(doctorId)) { System.out.println("Doctor not found."); return; }
        if (!patients.containsKey(patientId)) { System.out.println("Patient not found."); return; }
        String key = doctorId + "@" + slot;
        if (appointments.containsKey(key)) { System.out.println("Slot already booked!"); return; }
        appointments.put(key, patientId);
        log("Appointment " + key + " for " + patientId);
        System.out.println("Appointment booked.");
    }

    static void showQueue() {
        if (triage.isEmpty()) { System.out.println("Triage queue is empty."); return; }
        List<Patient> copy = new ArrayList<>(triage);
        copy.sort(triage.comparator());
        int i = 1;
        for (Patient p : copy) System.out.println(i++ + ". " + p.name + " - severity " + p.severity);
    }

    static void showAll() {
        System.out.println("--- Patients (sorted by ID) ---");
        for (String id : patientIds) {
            Patient p = patients.get(id);
            System.out.println(p + " | Visits: " + p.visits);
        }
        System.out.println("--- Doctors ---");
        for (Doctor d : doctors.values()) System.out.println(d);
        System.out.println("--- Appointments ---");
        appointments.forEach((k, v) -> System.out.println(k + " -> " + v));
    }

    static void bySpec(String sp) {
        List<String> ids = bySpeciality.get(sp.toLowerCase());
        if (ids == null) { System.out.println("No doctors for that speciality."); return; }
        for (String id : ids) System.out.println(doctors.get(id));
    }

    static void showLog() {
        if (eventLog.isEmpty()) System.out.println("No events yet.");
        for (String e : eventLog) System.out.println("* " + e);
    }

    // ---------- Input helpers ----------
    static String ask(String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }
    static int askInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(ask(prompt)); }
            catch (NumberFormatException e) { System.out.println("Enter a number."); }
        }
    }

    // ---------- Demo (used when no keyboard input is available, e.g. some online compilers) ----------
    static void demo() {
        System.out.println("=== DEMO MODE ===");
        addDoctor("D1", "Rao", "Cardiology");
        addDoctor("D2", "Mehta", "Neurology");
        registerPatient("P1", "Ravi", 45);
        registerPatient("P2", "Anita", 30);
        registerPatient("P3", "Kiran", 62);
        registerPatient("P1", "Duplicate", 20);
        triagePatient("P1", 2);
        triagePatient("P2", 4);
        triagePatient("P3", 5);
        System.out.println("\nTriage queue:"); showQueue();
        System.out.println();
        treatNext(); treatNext();
        book("D1", "10:00", "P1");
        book("D1", "10:00", "P2");
        System.out.println("\nCardiology doctors:"); bySpec("cardiology");
        System.out.println(); showAll();
        System.out.println("\nEvent log:"); showLog();
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        sc = new Scanner(System.in);
        if (!sc.hasNextLine()) { demo(); return; }

        while (true) {
            System.out.println("\n===== SmartCare Hospital Management System =====");
            System.out.println("1. Add doctor");
            System.out.println("2. Register patient");
            System.out.println("3. Triage patient (severity 1-5)");
            System.out.println("4. Treat next patient");
            System.out.println("5. Show triage queue");
            System.out.println("6. Book appointment");
            System.out.println("7. Doctors by speciality");
            System.out.println("8. Show all records");
            System.out.println("9. Show event log");
            System.out.println("0. Exit");
            if (!sc.hasNextLine()) break;
            int ch = askInt("Choice: ");
            switch (ch) {
                case 1: addDoctor(ask("Doctor ID: "), ask("Name: "), ask("Speciality: ")); break;
                case 2: registerPatient(ask("Patient ID: "), ask("Name: "), askInt("Age: ")); break;
                case 3: triagePatient(ask("Patient ID: "), askInt("Severity (1=low, 5=critical): ")); break;
                case 4: treatNext(); break;
                case 5: showQueue(); break;
                case 6: book(ask("Doctor ID: "), ask("Slot (e.g. 10:00): "), ask("Patient ID: ")); break;
                case 7: bySpec(ask("Speciality: ")); break;
                case 8: showAll(); break;
                case 9: showLog(); break;
                case 0: System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }
}

