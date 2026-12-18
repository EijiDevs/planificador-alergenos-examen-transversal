package cl.duoc.planner.model;

public abstract class Cleaning {
    /**@return */
    public abstract int getMinutes();

    /**@return */
    public abstract String getName();

    public String getDescription() {
        if(getMinutes() == 0) {
            return getName();
        }

        return getName() + ", " + getMinutes() + " min";
    }

    /**@param previous
     * @param next*/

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
