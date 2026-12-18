package cl.duoc.planner.model;

import cl.duoc.planner.BusinessRuleException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ShiftPlan {
    public static final LocalTime SHIFT_START = LocalTime.of(8, 0);
    public static final int SHIFT_MINUTES = 480;
    private final LocalDate date;
    private Product startingProduct;
    private final List<Order> orders;
    public ShiftPlan (LocalDate date, Product startingProduct, List<Order> orders) {
        this.date = date;
        this.startingProduct = startingProduct;
        this.orders = new ArrayList<>(orders);
    }

    public LocalDate getDate() {return date;}
    public Product getStartingProduct() {return startingProduct;}
    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public boolean containsOrder(String code) {
        for (Order o : orders) {
            if(o.getCode().equals(code)) {
                return true;
            }
        }

        return false;
    }

    public void setStartingProduct(Product startingProduct) {
        this.startingProduct = startingProduct;
    }


    public void addOrder(Order order) {
        if (containsOrder(order.getCode())) {
            throw new BusinessRuleException("El pedido " + order.getCode() + " ya está en la cola");
        }
        orders.add(order);
    }

    public void removeOrder(int index) {
        orders.remove(index);
    }

    public void moveUp(int index) {
        if (index > 0) {
            Collections.swap(orders, index, index - 1);
        }
    }

    public void moveDown(int index) {
        if(index < orders.size() - 1) {
            Collections.swap(orders, index, index + 1);
        }
    }

    public void sortByAllergenLadder() {
        orders.sort(Comparator.comparing((Order o) -> !o.isUrgent()).thenComparingInt(o -> o.getProduct().getAllergens().size()).thenComparing(o -> o.getProduct().getSku()).thenComparing(Order::getCode));
    }

    public List<PlanItem> getItems() {
        List<PlanItem> items = new ArrayList<>();
        Product previous = startingProduct;
        int clock = 0;
        int position = 1;

        for (Order o : orders) {
            Cleaning cleaning = Cleaning.between(previous, o.getProduct());
            clock += cleaning.getMinutes() + o.getProductionMinutes();

            items.add(new PlanItem(position++, o, cleaning, clock));
            previous = o.getProduct();
        }
        return items;

    }
    public int getProductionMinutes() {
        int total = 0;
        for (Order o : orders) {
            total += o.getProductionMinutes();
        }
        return total;
    }

    public int getCleaningMinutes() {
        int total = 0;
        for (PlanItem item : getItems()) {
            total += item.getCleaning().getMinutes();
        }

        return total;
    }



    public int getTotalMinutes() {
        return getProductionMinutes() + getCleaningMinutes();
    }

    public LocalTime getEndTime() {
        return SHIFT_START.plusMinutes(getTotalMinutes());
    }

    public boolean isExceeded() {
        return getTotalMinutes() > SHIFT_MINUTES;
    }

    public int getOvertimeMinutes() {
        return Math.max(0, getTotalMinutes() - SHIFT_MINUTES);
    }

    public boolean hasLateUrgent() {
        for (PlanItem item : getItems()) {
            if (!item.meetsDispatch()) {
                return true;
            }
        }

        return false;
    }

    public boolean isEmpty() {
        return orders.isEmpty();
    }

    public Product getLastProduct() {
        if(orders.isEmpty()) {
            return startingProduct;
        }

        return orders.get(orders.size()- 1).getProduct();
    }
}
