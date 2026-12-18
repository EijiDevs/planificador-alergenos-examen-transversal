package cl.duoc.planner.model;

public class QuickChange extends Cleaning {

    public static final int MINUTES = 15;

    @Override
    public int getMinutes() {
        return MINUTES;
    }

    @Override
    public String getName() {
        return "Cambio rápido";
    }
}
