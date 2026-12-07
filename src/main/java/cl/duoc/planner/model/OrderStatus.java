package cl.duoc.planner.model;

public enum OrderStatus {
    PENDING("Pendiente"), PLANNED("Planificado");

    public final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    private String getOrderStatus() {
        return label;
    }
}
