package mms;

public class Performance {
    private int month;   // 1..12
    private int year;    // e.g., 2025
    private boolean goalAchieved;
    private int rating;  // 1..5

    public Performance(int month, int year, boolean goalAchieved, int rating) {
        this.month = month;
        this.year = year;
        this.goalAchieved = goalAchieved;
        this.rating = rating;
    }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public boolean isGoalAchieved() { return goalAchieved; }
    public void setGoalAchieved(boolean goalAchieved) { this.goalAchieved = goalAchieved; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String toSummary() {
        return String.format("%02d/%d | Achieved: %s | Rating: %d",
                month, year, goalAchieved, rating);
    }
}

