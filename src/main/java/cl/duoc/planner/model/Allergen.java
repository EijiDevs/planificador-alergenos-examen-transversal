package cl.duoc.planner.model;

import java.util.Objects;

/**
 * An allergen from the plant's catalog (alergeno table). Two allergens are equal when they share the id.
 */
public class Allergen {
    private final int id;
    private final String name;

    public Allergen(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Allergen allergen && allergen.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
