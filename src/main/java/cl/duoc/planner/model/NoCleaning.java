package cl.duoc.planner.model;

public class NoCleaning extends Cleaning {

    @Override
    public int getMinutes() {
        return 0;
    }

    @Override
    public String getName() {
        return "Sin limpieza";
    }
}
