package cl.duoc.planner.model;

/**
 * The cleaning the line needs between two products. Each subclass defines its minutes and name.
 */
public abstract class Cleaning {
    public abstract int getMinutes();

    public abstract String getName();

    public String getDescription() {
        if(getMinutes() == 0) {
            return getName();
        }

        return getName() + ", " + getMinutes() + " min";
    }

    /**
     * Same product (or a clean line): no cleaning. Next product has every allergen of the previous one: quick change.
     * Otherwise: deep wash.
     */
    public static Cleaning between(Product previous, Product next) {
        if(previous == null || previous.getSku().equals(next.getSku())) {
            return new NoCleaning();
        }

        if (next.getAllergens().containsAll(previous.getAllergens())) {
            return new QuickChange();
        }

        return new DeepWash();
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
