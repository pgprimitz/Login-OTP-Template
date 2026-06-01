package nutellim.domain;

import java.util.List;

public class StepsSummary {
    private int totalSteps;
    private double averageSteps;
    private int targetAchievedDays; // Días que cumplieron la meta de >= 10,000 pasos
    private List<DailyStep> history;

    public StepsSummary(int totalSteps, double averageSteps, int targetAchievedDays, List<DailyStep> history) {
        this.totalSteps = totalSteps;
        this.averageSteps = averageSteps;
        this.targetAchievedDays = targetAchievedDays;
        this.history = history;
    }

    public int getTotalSteps() {
        return totalSteps;
    }

    public void setTotalSteps(int totalSteps) {
        this.totalSteps = totalSteps;
    }

    public double getAverageSteps() {
        return averageSteps;
    }

    public void setAverageSteps(double averageSteps) {
        this.averageSteps = averageSteps;
    }

    public int getTargetAchievedDays() {
        return targetAchievedDays;
    }

    public void setTargetAchievedDays(int targetAchievedDays) {
        this.targetAchievedDays = targetAchievedDays;
    }

    public List<DailyStep> getHistory() {
        return history;
    }

    public void setHistory(List<DailyStep> history) {
        this.history = history;
    }
}
