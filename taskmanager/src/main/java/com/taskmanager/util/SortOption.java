package main.java.com.taskmanager.util;


public class SortOption {
    public enum SortBy { DUE_DATE, PRIORITY, ID }
    public enum Order { ASC, DESC }

    private SortBy sortBy;
    private Order order;

    public SortOption() {}

    public SortOption(SortBy sortBy, Order order) {
        this.sortBy = sortBy; this.order = order;
    }

    public SortBy getSortBy() { return sortBy; }
    public void setSortBy(SortBy sortBy) { this.sortBy = sortBy; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}

