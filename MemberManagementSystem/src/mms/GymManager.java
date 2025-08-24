package mms;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GymManager {
    private final List<Member> members = new ArrayList<>();

    public List<Member> getMembers() { return members; }

    // ===== CRUD =====
    public void addMember(Member m) {
        if (findById(m.getId()) != null) {
            throw new IllegalArgumentException("A member with ID " + m.getId() + " already exists.");
        }
        members.add(m);
    }

    public boolean deleteMember(String id) {
        return members.removeIf(m -> m.getId().equalsIgnoreCase(id));
    }

    public Member findById(String id) {
        for (Member m : members) {
            if (m.getId().equalsIgnoreCase(id)) return m;
        }
        return null;
    }

    public List<Member> findByName(String query) {
        String q = query.toLowerCase();
        return members.stream()
                .filter(m -> m.getFullName().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Member> findByRating(int rating) {
        return members.stream()
                .filter(m -> m.getPerformance() != null && m.getPerformance().getRating() == rating)
                .collect(Collectors.toList());
    }

    public boolean updateMemberName(String id, String newFirst, String newLast) {
        Member m = findById(id);
        if (m == null) return false;
        m.setFirstName(newFirst);
        m.setLastName(newLast);
        return true;
    }

    public boolean updatePerformance(String id, Performance p) {
        Member m = findById(id);
        if (m == null) return false;
        m.setPerformance(p);
        return true;
    }

    public boolean updateBaseFee(String id, double newBaseFee) {
        Member m = findById(id);
        if (m == null) return false;
        m.setBaseMonthlyFee(newBaseFee);
        return true;
    }

    // ===== Letters =====
    public String appreciationLetter(Member m) {
        return "Dear " + m.getFullName() + ",\n"
                + "Great job achieving your monthly goal! Your new fee is $"
                + String.format("%.2f", m.calculateFee()) + ". Keep it up!";
    }

    public String reminderLetter(Member m) {
        return "Hello " + m.getFullName() + ",\n"
                + "We noticed you didn’t reach your monthly goal. Let us know if you’d like help planning next month!";
    }

    // ===== File I/O (CSV) =====
    public void loadFromCsv(Path path) throws IOException {
        members.clear();
        if (!Files.exists(path)) throw new FileNotFoundException("File not found: " + path);
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            int row = 0;
            while ((line = br.readLine()) != null) {
                row++;
                if (row == 1 && line.toLowerCase().startsWith("type,")) continue; // header
                if (line.trim().isEmpty()) continue;
                try {
                    members.add(parseCsv(line));
                } catch (Exception ex) {
                    System.err.println("Skipping bad row " + row + ": " + ex.getMessage());
                }
            }
        }
    }

    public void saveToCsv(Path path) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(path))) {
            pw.println("type,id,first,last,baseFee,month,year,achieved,rating,trainerFee");
            for (Member m : members) {
                pw.println(m.toCsv());
            }
        }
    }

    private Member parseCsv(String line) {
        // CSV: type,id,first,last,baseFee,month,year,achieved,rating,trainerFee
        String[] t = line.split(",", -1);
        if (t.length < 9) throw new IllegalArgumentException("Expected at least 9 columns.");
        String type = t[0].trim();
        String id = t[1].trim();
        String first = t[2].trim();
        String last = t[3].trim();
        double baseFee = Double.parseDouble(t[4].trim());
        int month = Integer.parseInt(t[5].trim());
        int year = Integer.parseInt(t[6].trim());
        boolean achieved = Boolean.parseBoolean(t[7].trim());
        int rating = Integer.parseInt(t[8].trim());
        double trainerFee = (t.length >= 10 && !t[9].trim().isEmpty())
                ? Double.parseDouble(t[9].trim()) : 0.0;

        Performance p = new Performance(month, year, achieved, rating);
        if ("TRAINER".equalsIgnoreCase(type)) {
            return new TrainerMember(id, first, last, baseFee, p, trainerFee);
        } else {
            return new RegularMember(id, first, last, baseFee, p);
        }
    }
}
