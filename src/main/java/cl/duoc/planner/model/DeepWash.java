package cl.duoc.planner.model;

public class DeepWash extends Cleaning{

    public static final int MINUTES = 180;

    @Override
    public int getMinutes() {
        return MINUTES;
    }

    @Override
    public String getName() {
        return "Lavado profundo";
    }
}
