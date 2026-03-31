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

    public void setPeriod(String period) {
        this.period = period;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    @Override
    public String toString() {
        return period + "," + cost;
    }
}
