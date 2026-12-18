package cl.duoc.planner.model;

import java.util.HashSet;
import java.util.Set;

public class Product {
    private String sku;
    private String name;
    private int minutesPerBatch;
    private Set<Allergen> allergens;
    private boolean active;

    public Product (String sku, String name, int minutesPerBatch, Set<Allergen> allergens, boolean active) {
        this.sku = sku;
        this.name = name;
        this.minutesPerBatch = minutesPerBatch;
        this.allergens = new HashSet<>(allergens);
        this.active = active;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMinutesPerBatch() {
        return minutesPerBatch;
    }

    public void setMinutesPerBatch(int minutesPerBatch) {
        if (minutesPerBatch <= 0) {
            throw new IllegalArgumentException("Los minutos por lote deben ser mayores que cero");
        }
        this.minutesPerBatch = minutesPerBatch;
    }

    public Set<Allergen> getAllergens() {
        return allergens;
    }

    public void setAllergens(Set<Allergen> allergens) {
        this.allergens.clear();
        this.allergens.addAll(allergens);
    }

    public boolean isActive() {
        return active;
    }

    public void setIsActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return name;
    }
}
