package cl.duoc.planner.model;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class PlanItem {

    private final int position;
    private final Order order;
    private final Cleaning cleaning;
    private final int endMinute;

    public PlanItem(int position, Order order, Cleaning cleaning, int endMinutes) {
        this.position = position;
        this.order = order;
        this.cleaning = cleaning;
        this.endMinute = endMinutes;

    }

    public int getPosition() {return position;}
    public Order getOrder() {return order;}
    public Cleaning getCleaning() {return cleaning;}
    public int getEndMinute() {return endMinute;}

    public LocalTime getEndTime() {
        return ShiftPlan.SHIFT_START.plusMinutes(endMinute);
    }

    public boolean isOverTime() {
        return endMinute > ShiftPlan.SHIFT_MINUTES;
    }

    public boolean meetsDispatch() {
        if(!order.isUrgent()) {
            return true;
        }
        long dispatchMinute = ChronoUnit.MINUTES.between(ShiftPlan.SHIFT_START, order.getDispatchTime());

        return endMinute <= dispatchMinute;
    }

}
