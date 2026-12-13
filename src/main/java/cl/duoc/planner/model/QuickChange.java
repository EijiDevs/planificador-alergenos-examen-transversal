package cl.duoc.planner.model;

public class QuickChange extends Cleaning {

    @Override
    public int getMinutes() {
        return MINUTES;
    }

    @Override
    public String getName() {
        return "Cambio rapido";
    }
}
