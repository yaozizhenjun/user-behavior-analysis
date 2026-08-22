package com.yaozizhenjun.uba.domain.acceleration.model;

public class CostEstimate {

    private final long estimatedRows;
    private final int estimatedCost;
    private final int priority;

    public CostEstimate(long estimatedRows, int priority) {
        this(estimatedRows, priority, priority);
    }

    public CostEstimate(long estimatedRows, int estimatedCost, int priority) {
        this.estimatedRows = estimatedRows;
        this.estimatedCost = estimatedCost;
        this.priority = priority;
    }

    public long getEstimatedRows() {
        return estimatedRows;
    }

    public int getEstimatedCost() {
        return estimatedCost;
    }

    public int getPriority() {
        return priority;
    }

    public boolean betterThan(CostEstimate other) {
        if (other == null) {
            return true;
        }
        if (estimatedCost != other.estimatedCost) {
            return estimatedCost < other.estimatedCost;
        }
        if (estimatedRows != other.estimatedRows) {
            return estimatedRows < other.estimatedRows;
        }
        return priority < other.priority;
    }
}
