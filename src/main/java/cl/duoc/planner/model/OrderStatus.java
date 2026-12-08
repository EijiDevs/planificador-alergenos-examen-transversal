package cl.duoc.planner.model;

public enum OrderStatus {
    PENDING("Pendiente"), PLANNED("Planificado");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getOrderStatus() {
        return label;
    }
}
