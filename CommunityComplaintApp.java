import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

class Complaint implements Serializable {
    private static int counter = 1;
    private int id;
    private String category;
    private String description;
    private String status;
    private String raisedBy;
    private String priority;
    private String createdAt;

    Complaint(String category, String description, String raisedBy, String priority) {
        this.id = counter++;
        this.category = category;
        this.description = description;
        this.raisedBy = raisedBy;
        this.priority = priority;
        this.status = "Pending";
        this.createdAt = LocalDateTime.now().toString();
    }

    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Complaint ID: " + id +
               " | Category: " + category +
               " | Description: " + description +
               " | Priority: " + priority +
               " | Status: " + status +
               " | Raised By: " + raisedBy +
               " | Created At: " + createdAt;
    }
}

public class CommunityComplaintApp {
    private static final String FILE_NAME = "complaints.ser";
    private static List<Complaint> complaints = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        loadFromFile();

        while (true) {
            System.out.println("\n=== Community Complaint Management ===");
            System.out.println("1. Add Complaint");
            System.out.println("2. View Complaints");
            System.out.println("3. Update Complaint Status (Admin)");
            System.out.println("4. Search Complaints by Category/Status");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid input, please enter a number.");
                continue;
            }

            switch (choice) {
                case 1: addComplaint(); break;
                case 2: viewComplaints(); break;
                case 3: updateStatus(); break;
                case 4: searchComplaints(); break;
                case 5:
                    saveToFile();
                    System.out.println("Exiting system. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void addComplaint() {
        System.out.println("Select Category: 1) Road  2) Water  3) Electricity  4) Other");
        String category;
        switch (sc.nextLine()) {
            case "1": category = "Road"; break;
            case "2": category = "Water"; break;
            case "3": category = "Electricity"; break;
            default: category = "Other"; break;
        }

        System.out.print("Enter Description: ");
        String desc = sc.nextLine();

        System.out.print("Enter Your Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Priority (Low/Medium/High): ");
        String priority = sc.nextLine();

        Complaint c = new Complaint(category, desc, name, priority);
        complaints.add(c);
        saveToFile();
        System.out.println("✅ Complaint registered successfully with ID " + c.getId());
    }

    private static void viewComplaints() {
        if (complaints.isEmpty()) {
            System.out.println("No complaints available.");
        } else {
            System.out.println("--- All Complaints ---");
            for (Complaint c : complaints) {
                System.out.println(c);
            }
        }
    }

    private static void updateStatus() {
        System.out.print("Enter Complaint ID to update: ");
        int id;
        try {
            id = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid ID.");
            return;
        }

        for (Complaint c : complaints) {
            if (c.getId() == id) {
                System.out.print("Enter new status (In Progress/Resolved): ");
                String status = sc.nextLine();
                c.setStatus(status);
                saveToFile();
                System.out.println("✅ Status updated for Complaint ID " + id);
                return;
            }
        }
        System.out.println("Complaint ID not found.");
    }

    private static void searchComplaints() {
        System.out.println("Search by: 1) Category  2) Status");
        String choice = sc.nextLine();
        if (choice.equals("1")) {
            System.out.print("Enter Category (Road/Water/Electricity/Other): ");
            String cat = sc.nextLine();
            complaints.stream()
                      .filter(c -> c.getCategory().equalsIgnoreCase(cat))
                      .forEach(System.out::println);
        } else if (choice.equals("2")) {
            System.out.print("Enter Status (Pending/In Progress/Resolved): ");
            String st = sc.nextLine();
            complaints.stream()
                      .filter(c -> c.getStatus().equalsIgnoreCase(st))
                      .forEach(System.out::println);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void saveToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(complaints);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            complaints = (List<Complaint>) in.readObject();
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}
