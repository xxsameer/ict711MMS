package mms;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public class MemberManagementSystem {
    private static final Scanner SC = new Scanner(System.in);
    private static final GymManager manager = new GymManager();

    // Default: CSV in the PROJECT ROOT (same level as src)
    private static Path currentFile = Paths.get("member_data.csv");

    public static void main(String[] args) {
        System.out.println("===== Member Management System =====");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = SC.nextLine().trim();
            try {
                switch (choice) {
                    case "1": {
                        Path p = askFile("Enter CSV to load (will read)");
                        manager.loadFromCsv(p);
                        System.out.println("Loaded " + manager.getMembers().size() + " members from " + p);
                        break;
                    }
                    case "2": {
                        addMemberFlow();
                        Path p = askFile("Save to CSV (new or overwrite)");
                        manager.saveToCsv(p);
                        System.out.println("Saved to " + p);
                        break;
                    }
                    case "3": {
                        updateMemberFlow();
                        Path p = askFile("Save to CSV (new or overwrite)");
                        manager.saveToCsv(p);
                        System.out.println("Saved to " + p);
                        break;
                    }
                    case "4": {
                        deleteMemberFlow();
                        Path p = askFile("Save to CSV (new or overwrite)");
                        manager.saveToCsv(p);
                        System.out.println("Saved to " + p);
                        break;
                    }
                    case "5": {
                        Path p = askFile("Enter CSV to (re)load");
                        manager.loadFromCsv(p);
                        queryFlow();
                        break;
                    }
                    case "6":
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Try 1-6.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Load records in a new file to access latest records");
        System.out.println("2. Add new members and save to a new file");
        System.out.println("3. Update member information and save to a new file");
        System.out.println("4. Delete member and save to a new file");
        System.out.println("5. Load new file to view / query member details");
        System.out.println("6. Exit");
        System.out.print("Please choose an option: ");
    }

    // Prompts for a path; Enter uses the current default.
    // If that file isn't found, it will also try src/mms/<filename> as a fallback.
    private static Path askFile(String prompt) {
        System.out.print(prompt + " (Enter to use " + currentFile + "): ");
        String in = SC.nextLine().trim();
        Path chosen = in.isEmpty() ? currentFile : Paths.get(in);

        if (!Files.exists(chosen)) {
            // Fallback to src/mms/<filename> if the first choice doesn't exist
            Path fallback = Paths.get("src/mms").resolve(chosen.getFileName().toString());
            if (Files.exists(fallback)) {
                chosen = fallback;
            }
        }

        // Remember last used path for the next prompt
        currentFile = chosen;
        return chosen;
    }

    private static void addMemberFlow() {
        System.out.print("Type (REGULAR/TRAINER): ");
        String type = SC.nextLine().trim();

        System.out.print("ID: ");
        String id = SC.nextLine().trim();

        System.out.print("First name: ");
        String first = SC.nextLine().trim();

        System.out.print("Last name: ");
        String last = SC.nextLine().trim();

        double base = askDouble("Base monthly fee: ");

        int month = askInt("Performance month (1-12): ");
        int year = askInt("Performance year (e.g., 2025): ");
        boolean achieved = askBoolean("Goal achieved? (true/false): ");
        int rating = askInt("Rating (1-5): ");
        Performance p = new Performance(month, year, achieved, rating);

        if ("TRAINER".equalsIgnoreCase(type)) {
            double trainerFee = askDouble("Trainer fee: ");
            manager.addMember(new TrainerMember(id, first, last, base, p, trainerFee));
        } else {
            manager.addMember(new RegularMember(id, first, last, base, p));
        }
        System.out.println("Member added.");
    }

    private static void updateMemberFlow() {
        System.out.print("Enter member ID to update: ");
        String id = SC.nextLine().trim();
        Member m = manager.findById(id);
        if (m == null) {
            System.out.println("No member with ID " + id);
            return;
        }
        System.out.println("Found: " + m);

        System.out.println("What do you want to update?");
        System.out.println("1) Name  2) Base Fee  3) Performance  4) Convert REGULAR<->TRAINER");
        System.out.print("Choice: ");
        String ch = SC.nextLine().trim();

        switch (ch) {
            case "1":
                System.out.print("New first name: ");
                String nf = SC.nextLine().trim();
                System.out.print("New last name: ");
                String nl = SC.nextLine().trim();
                manager.updateMemberName(id, nf, nl);
                System.out.println("Name updated.");
                break;
            case "2":
                double newBase = askDouble("New base fee: ");
                manager.updateBaseFee(id, newBase);
                System.out.println("Base fee updated.");
                break;
            case "3":
                int month = askInt("Month (1-12): ");
                int year = askInt("Year: ");
                boolean ach = askBoolean("Achieved? (true/false): ");
                int rating = askInt("Rating (1-5): ");
                manager.updatePerformance(id, new Performance(month, year, ach, rating));
                System.out.println("Performance updated.");
                break;
            case "4":
                if (m instanceof TrainerMember) {
                    Member reg = new RegularMember(m.getId(), m.getFirstName(), m.getLastName(),
                            m.getBaseMonthlyFee(), m.getPerformance());
                    manager.deleteMember(m.getId());
                    manager.addMember(reg);
                    System.out.println("Converted to REGULAR.");
                } else {
                    double tf = askDouble("Trainer fee: ");
                    Member tr = new TrainerMember(m.getId(), m.getFirstName(), m.getLastName(),
                            m.getBaseMonthlyFee(), m.getPerformance(), tf);
                    manager.deleteMember(m.getId());
                    manager.addMember(tr);
                    System.out.println("Converted to TRAINER.");
                }
                break;
            default:
                System.out.println("No changes made.");
        }
    }

    private static void deleteMemberFlow() {
        System.out.print("Enter member ID to delete: ");
        String id = SC.nextLine().trim();
        boolean ok = manager.deleteMember(id);
        System.out.println(ok ? "Deleted." : "No such ID.");
    }

    private static void queryFlow() {
        System.out.println("Query by: 1) ID  2) Name  3) Rating  4) List All  5) Letters");
        System.out.print("Choice: ");
        String ch = SC.nextLine().trim();
        switch (ch) {
            case "1":
                System.out.print("ID: ");
                Member byId = manager.findById(SC.nextLine().trim());
                System.out.println(byId == null ? "Not found." : byId);
                break;
            case "2":
                System.out.print("Name contains: ");
                List<Member> byName = manager.findByName(SC.nextLine().trim());
                byName.forEach(System.out::println);
                System.out.println("Total: " + byName.size());
                break;
            case "3":
                int rating = askInt("Rating (1-5): ");
                List<Member> byRating = manager.findByRating(rating);
                byRating.forEach(System.out::println);
                System.out.println("Total: " + byRating.size());
                break;
            case "4":
                manager.getMembers().forEach(System.out::println);
                System.out.println("Total: " + manager.getMembers().size());
                break;
            case "5":
                System.out.print("ID for letter: ");
                Member m = manager.findById(SC.nextLine().trim());
                if (m == null) { System.out.println("Not found."); break; }
                if (m.getPerformance() != null && m.getPerformance().isGoalAchieved()) {
                    System.out.println(manager.appreciationLetter(m));
                } else {
                    System.out.println(manager.reminderLetter(m));
                }
                break;
            default:
                System.out.println("Back to main menu.");
        }
    }

    // ===== Helpers =====
    private static double askDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static int askInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static boolean askBoolean(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim().toLowerCase();
            if (s.equals("true") || s.equals("t") || s.equals("yes") || s.equals("y")) return true;
            if (s.equals("false") || s.equals("f") || s.equals("no") || s.equals("n")) return false;
            System.out.println("Enter true/false or yes/no.");
        }
    }
}
