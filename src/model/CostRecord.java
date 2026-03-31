package model;

public class CostRecord {
    private String period;
    private double cost;

    public CostRecord(String period, double cost) {
        this.period = period;
        this.cost = cost;
    }

    public String getPeriod() {
        return period;
    }

    public double getCost() {
        return cost;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public int getYear() {
        String[] parts = period.trim().split("\\s+");
        return Integer.parseInt(parts[1]);
    }

    public int getQuarter() {
        String[] parts = period.trim().split("\\s+");
        return Integer.parseInt(parts[0].substring(1));
    }

    @Override
    public String toString() {
        return period + "," + cost;
    }
}