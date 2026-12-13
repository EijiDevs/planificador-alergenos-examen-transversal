package cl.duoc.planner.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlan {
    private final LocalDate date;
    private final Product startingProduct;
    private final List<Order> orders;
    public ShiftPlan (LocalDate date, Product startingProduct, List<Order> orders) {
        this.date = date;
        this.startingProduct = startingProduct;
        this.orders = new ArrayList<>(orders);
    }

    public LocalDate getDate() {return date;}
    public Product getStartingProduct() {return startingProduct;}
    public List<Order> getOrders() {return orders;}

    public int getProductionMinutes() {
        int total = 0;
        for (Order o : orders) {
            total += o.getProductionMinutes();
        }
        return total;
    }

    public int getCleaningMinutes() {
        return 0;
    }

    public int getTotalMinutes() {
        return getProductionMinutes() + getCleaningMinutes();
    }
}
