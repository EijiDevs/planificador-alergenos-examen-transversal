package cl.duoc.planner.model;

public enum Allergen {
    MILK("Leche"), EGG("Huevo"), PEANUT("Maní"), SOY("Soya"), GLUTEN("Gluten");

    private final String label;
    Allergen(String label) {
        this.label = label;
    }

    public String getLabel() {return label ;}
}
