package com.hospital;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.ds.EmergencyQueue;
import com.hospital.ds.HospitalGraph;
import com.hospital.ds.UndoRedo;
import com.hospital.model.*;
import com.hospital.storage.JsonStore;

import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final JsonStore STORE = new JsonStore(Path.of("data"));
    private static String role = "GUEST";
    private static final EmergencyQueue emergencies = new EmergencyQueue();
    private static final HospitalGraph graph = new HospitalGraph();
    private static final UndoRedo history = new UndoRedo();

    public static void main(String[] args) {
        System.out.println("=== HOSPITAL PATIENT RECORD MANAGEMENT SYSTEM ===");
        if (!login()) return;
        while (true) {
            System.out.println("""

                1 Patients       2 Doctors          3 Appointments
                4 Medical notes  5 Pharmacy         6 Beds / Admission
                7 Laboratory     8 Billing          9 Dashboard
                10 CSV export    11 Backup           12 Emergency queue
                13 Graph demo    14 Undo/Redo demo   0 Exit
                """);
            try {
                switch (ask("Choice: ")) {
                    case "1" -> patients();
                    case "2" -> doctors();
                    case "3" -> appointments();
                    case "4" -> notes();
                    case "5" -> pharmacy();
                    case "6" -> beds();
                    case "7" -> lab();
                    case "8" -> billing();
                    case "9" -> dashboard();
                    case "10" -> csvExport();
                    case "11" -> backup();
                    case "12" -> emergency();
                    case "13" -> graphDemo();
                    case "14" -> undoDemo();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static boolean login() {
        for (int i = 0; i < 3; i++) {
            String u = ask("Username: ");
            String p = ask("Password: ");
            if (u.equals("admin") && p.equals("admin123")) { role = "ADMIN"; return true; }
            if (u.equals("doctor") && p.equals("doctor123")) { role = "DOCTOR"; return true; }
            if (u.equals("reception") && p.equals("reception123")) { role = "RECEPTIONIST"; return true; }
            if (u.equals("pharmacy") && p.equals("pharmacy123")) { role = "PHARMACIST"; return true; }
            if (u.equals("lab") && p.equals("lab123")) { role = "LAB"; return true; }
            System.out.println("Invalid login.");
        }
        return false;
    }

    private static String ask(String prompt) { System.out.print(prompt); return IN.nextLine().trim(); }
    private static boolean permitted(String... roles) {
        if (role.equals("ADMIN") || Arrays.asList(roles).contains(role)) return true;
        System.out.println("Access denied for role " + role); return false;
    }

    private static List<Patient> patientsData() { return STORE.read("patients.json", Patient.class); }
    private static List<Doctor> doctorsData() { return STORE.read("doctors.json", Doctor.class); }
    private static List<Appointment> appointmentsData() { return STORE.read("appointments.json", Appointment.class); }

    private static void patients() {
        if (!permitted("RECEPTIONIST", "DOCTOR")) return;
        System.out.println("1 Add patient  2 List patients");
        if (ask("> ").equals("1")) {
            List<Patient> list = patientsData();
            Patient p = new Patient(UUID.randomUUID().toString().substring(0, 8), ask("Name: "),
                    ask("Phone: "), ask("Age: "), ask("Gender: "), ask("Address: "));
            list.add(p); STORE.write("patients.json", list);
            System.out.println("Patient ID: " + p.id);
        } else {
            patientsData().forEach(p -> System.out.println(p));
        }
    }

    private static void doctors() {
        if (!permitted("RECEPTIONIST")) return;
        System.out.println("1 Add doctor  2 List doctors");
        if (ask("> ").equals("1")) {
            List<Doctor> list = doctorsData();
            Doctor d = new Doctor(UUID.randomUUID().toString().substring(0, 8),
                    ask("Name: "), ask("Specialization: "), ask("Phone: "));
            list.add(d); STORE.write("doctors.json", list);
            graph.addVertex("D:" + d.id);
            System.out.println("Doctor ID: " + d.id);
        } else doctorsData().forEach(System.out::println);
    }

    private static void appointments() {
        if (!permitted("RECEPTIONIST", "DOCTOR")) return;
        System.out.println("1 Schedule  2 List");
        if (ask("> ").equals("1")) {
            String pid = ask("Patient ID: "), did = ask("Doctor ID: ");
            if (patientsData().stream().noneMatch(p -> p.id.equals(pid)) ||
                doctorsData().stream().noneMatch(d -> d.id.equals(did))) {
                System.out.println("Patient or doctor ID not found."); return;
            }
            List<Appointment> list = appointmentsData();
            Appointment a = new Appointment(UUID.randomUUID().toString().substring(0, 8),
                    pid, did, ask("Date/time: "), "SCHEDULED");
            list.add(a); STORE.write("appointments.json", list);
            graph.addEdge("D:" + did, "P:" + pid);
            System.out.println("Appointment ID: " + a.id);
        } else appointmentsData().forEach(System.out::println);
    }

    private static void notes() {
        if (!permitted("DOCTOR")) return;
        List<MedicalNote> list = STORE.read("notes.json", MedicalNote.class);
        list.add(new MedicalNote(UUID.randomUUID().toString().substring(0, 8),
                ask("Patient ID: "), ask("Doctor ID: "), LocalDate.now().toString(), ask("Clinical note: ")));
        STORE.write("notes.json", list);
        System.out.println("Note saved.");
    }

    private static void pharmacy() {
        if (!permitted("PHARMACIST")) return;
        List<InventoryItem> list = STORE.read("inventory.json", InventoryItem.class);
        System.out.println("1 Add stock item  2 Dispense  3 List");
        String choice = ask("> ");
        if (choice.equals("1")) {
            list.add(new InventoryItem(UUID.randomUUID().toString().substring(0, 8),
                    ask("Medicine name: "), Integer.parseInt(ask("Quantity: ")),
                    ask("Expiry YYYY-MM: ")));
        } else if (choice.equals("2")) {
            String id = ask("Medicine ID: ");
            int qty = Integer.parseInt(ask("Quantity: "));
            InventoryItem item = list.stream().filter(x -> x.id.equals(id)).findFirst().orElseThrow();
            if (qty < 1 || item.quantity < qty) throw new IllegalArgumentException("Insufficient stock / invalid quantity");
            item.quantity -= qty;
        } else list.forEach(System.out::println);
        STORE.write("inventory.json", list);
    }

    private static void beds() {
        if (!permitted("RECEPTIONIST", "DOCTOR")) return;
        List<Bed> list = STORE.read("beds.json", Bed.class);
        System.out.println("1 Add bed  2 Admit  3 Discharge  4 List");
        String c = ask("> ");
        if (c.equals("1")) list.add(new Bed(UUID.randomUUID().toString().substring(0, 8), ask("Ward/room: ")));
        else if (c.equals("2")) {
            String id = ask("Bed ID: "), pid = ask("Patient ID: ");
            Bed b = list.stream().filter(x -> x.id.equals(id)).findFirst().orElseThrow();
            if (b.occupied) throw new IllegalStateException("Bed already occupied");
            if (patientsData().stream().noneMatch(p -> p.id.equals(pid))) throw new IllegalArgumentException("Patient not found");
            b.occupied = true; b.patientId = pid;
        } else if (c.equals("3")) {
            String id = ask("Bed ID: ");
            Bed b = list.stream().filter(x -> x.id.equals(id)).findFirst().orElseThrow();
            b.occupied = false; b.patientId = "";
        } else list.forEach(System.out::println);
        STORE.write("beds.json", list);
    }

    private static void lab() {
        if (!permitted("LAB", "DOCTOR")) return;
        List<LabOrder> list = STORE.read("labs.json", LabOrder.class);
        System.out.println("1 Create order  2 Complete order  3 List");
        String c = ask("> ");
        if (c.equals("1")) list.add(new LabOrder(UUID.randomUUID().toString().substring(0, 8), ask("Patient ID: "), ask("Test name: ")));
        else if (c.equals("2")) {
            String id = ask("Order ID: ");
            LabOrder order = list.stream().filter(x -> x.id.equals(id)).findFirst().orElseThrow();
            order.result = ask("Result: "); order.status = "COMPLETED";
        } else list.forEach(System.out::println);
        STORE.write("labs.json", list);
    }

    private static void billing() {
        if (!permitted("RECEPTIONIST")) return;
        List<Payment> list = STORE.read("payments.json", Payment.class);
        list.add(new Payment(ask("Patient ID: "), Double.parseDouble(ask("Amount: ")), LocalDate.now().toString()));
        STORE.write("payments.json", list);
        System.out.println("Payment recorded.");
    }

    private static void dashboard() {
        if (!permitted("ADMIN")) return;
        System.out.println("Patients: " + patientsData().size());
        System.out.println("Doctors: " + doctorsData().size());
        System.out.println("Appointments: " + appointmentsData().size());
        System.out.println("Occupied beds: " + STORE.read("beds.json", Bed.class).stream().filter(b -> b.occupied).count());
        System.out.println("Pending lab tests: " + STORE.read("labs.json", LabOrder.class).stream().filter(l -> "PENDING".equals(l.status)).count());
        System.out.println("Total recorded payments: " + STORE.read("payments.json", Payment.class).stream().mapToDouble(p -> p.amount).sum());
    }

    private static void csvExport() throws Exception {
        if (!permitted("RECEPTIONIST")) return;
        try (var w = Files.newBufferedWriter(Path.of("patients.csv"))) {
            w.write("id,name,phone,age,gender,address\\n");
            for (Patient p : patientsData()) {
                w.write(csv(p.id)+","+csv(p.name)+","+csv(p.phone)+","+csv(p.age)+","+csv(p.gender)+","+csv(p.address)+"\\n");
            }
        }
        System.out.println("Exported patients.csv");
    }
    private static String csv(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }

    private static void backup() throws Exception {
        if (!permitted("ADMIN")) return;
        Path data = Path.of("data");
        try (var out = new java.util.zip.ZipOutputStream(Files.newOutputStream(Path.of("hospital-backup.zip")));
             var paths = Files.list(data)) {
            for (Path p : paths.filter(Files::isRegularFile).toList()) {
                out.putNextEntry(new java.util.zip.ZipEntry(p.getFileName().toString()));
                Files.copy(p, out); out.closeEntry();
            }
        }
        System.out.println("Created hospital-backup.zip");
    }

    private static void emergency() {
        if (!permitted("DOCTOR")) return;
        emergencies.add(ask("Patient ID: "), ask("Case description: "), Integer.parseInt(ask("Severity 1-5: ")));
        System.out.println("Next priority case: " + emergencies.next());
    }

    private static void graphDemo() {
        if (!permitted("ADMIN", "DOCTOR")) return;
        System.out.println("Graph BFS/DFS is available in HospitalGraph; connect doctor and patient IDs through appointments.");
        System.out.println("Vertices currently in this session: " + graph.vertexCount());
    }

    private static void undoDemo() {
        int[] value = {0};
        history.execute(new UndoRedo.Command() {
            public void execute() { value[0]++; }
            public void undo() { value[0]--; }
        });
        System.out.println("Demo value after command: " + value[0]);
        history.undo();
        System.out.println("After undo: " + value[0]);
        history.redo();
        System.out.println("After redo: " + value[0]);
    }
}
