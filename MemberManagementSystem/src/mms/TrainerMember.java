package mms;

public class TrainerMember extends Member {
    private double trainerFee; // extra monthly fee for personal trainer

    public TrainerMember(String id, String firstName, String lastName,
                         double baseMonthlyFee, Performance performance, double trainerFee) {
        super(id, firstName, lastName, baseMonthlyFee, performance);
        this.trainerFee = trainerFee;
    }

    public double getTrainerFee() { return trainerFee; }
    public void setTrainerFee(double trainerFee) { this.trainerFee = trainerFee; }

    @Override
    public double calculateFee() {
        double fee = getBaseMonthlyFee() + trainerFee;
        Performance p = getPerformance();
        if (p != null && p.isGoalAchieved()) {
            // smaller discount vs regular because trainer resources cost more
            double discountPct = 0.05 + Math.max(0, p.getRating() - 3) * 0.005;
            fee *= (1.0 - discountPct);
        }
        return Math.max(0, Math.round(fee * 100) / 100.0);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | TrainerFee: $%.2f", trainerFee);
    }
}
