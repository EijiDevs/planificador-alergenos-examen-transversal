package cl.duoc.planner.model;
import cl.duoc.planner.BusinessRuleException;

import java.time.LocalDate;
import java.time.LocalTime;


public class Order {
    private String code;
    private Product product;
    private int batches;
    private LocalDate deliveryDate;
    private boolean urgent;
    private LocalTime dispatchTime;
    private OrderStatus status;

    public Order(String code, Product product, int batches, LocalDate deliveryDate, boolean urgent, LocalTime distpatchTime) {
        this(code, product, batches, deliveryDate, urgent, distpatchTime, OrderStatus.PENDING);
    }

    public Order(String code, Product product, int batches, LocalDate deliveryDate, boolean urgent, LocalTime distpatchTime, OrderStatus status) {
        this.code = code;
        this.product = product;
        this.deliveryDate = deliveryDate;
        this.status = status;
        setBatches(batches);
        setUrgent(urgent, distpatchTime);
    }

    public int getProductionMinutes() {
        return batches * product.getMinutesPerBatch();
    }

    public boolean isLate(LocalDate planDate) {
        return status == OrderStatus.PENDING && deliveryDate.isBefore(planDate);
    }

    public boolean isEditable() {
        return status == OrderStatus.PENDING;
    }

    public String getCode() {return code;}
    public Product getProduct() {return product;}
    public int getBatches() {return batches;}
    public LocalDate getDeliveryDate() {return deliveryDate;}
    public boolean isUrgent() {return urgent;}
    public LocalTime getDispatchTime() {return dispatchTime;}
    public OrderStatus getStatus() {return status;}


    public void setProduct(Product product) {
        this.product = product;
    }

    public void setBatches(int batches) {
        if (batches <= 0){
            throw new BusinessRuleException("Un pedido urgente necesita la hora de despacho");
        }

        this.batches = batches;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public void setUrgent(boolean urgent, LocalTime dispatchTime) {
        if(urgent && dispatchTime == null) {
            throw new BusinessRuleException("Un pedido urgente necesita una hora de despacho");
        }

        this.urgent = urgent;
        this.dispatchTime = urgent ? dispatchTime : null;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
