package mms;

public abstract class Member {
    private String id;
    private String firstName;
    private String lastName;
    private double baseMonthlyFee;
    private Performance performance;

    protected Member(String id, String firstName, String lastName,
                     double baseMonthlyFee, Performance performance) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.baseMonthlyFee = baseMonthlyFee;
        this.performance = performance;
    }

    // Polymorphic fee calculation
    public abstract double calculateFee();

    // Getters / setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public double getBaseMonthlyFee() { return baseMonthlyFee; }
    public void setBaseMonthlyFee(double baseMonthlyFee) { this.baseMonthlyFee = baseMonthlyFee; }

    public Performance getPerformance() { return performance; }
    public void setPerformance(Performance performance) { this.performance = performance; }

    public String getFullName() { return firstName + " " + lastName; }

    @Override
    public String toString() {
        return String.format("%s (%s) | Base: $%.2f | Perf: %s | Due: $%.2f",
                getFullName(), id, baseMonthlyFee,
                performance == null ? "n/a" : performance.toSummary(),
                calculateFee());
    }

    /** CSV format: type,id,first,last,baseFee,month,year,achieved,rating,trainerFee */
    public String toCsv() {
        String type = (this instanceof TrainerMember) ? "TRAINER" : "REGULAR";
        int month = performance == null ? 0 : performance.getMonth();
        int year = performance == null ? 0 : performance.getYear();
        boolean achieved = performance != null && performance.isGoalAchieved();
        int rating = performance == null ? 0 : performance.getRating();
        double trainerFee = (this instanceof TrainerMember) ? ((TrainerMember) this).getTrainerFee() : 0.0;

        return String.join(",",
                type, id, firstName, lastName,
                String.valueOf(baseMonthlyFee),
                String.valueOf(month), String.valueOf(year),
                String.valueOf(achieved), String.valueOf(rating),
                String.valueOf(trainerFee));
    }
}

