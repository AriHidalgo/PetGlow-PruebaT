package model.enums;

public enum Tamano {
    PEQUENO("Pequeño", 0),
    MEDIANO("Mediano", 5000),
    GRANDE("Grande", 10000);

    private final String descripcion;
    private final int recargo;

    Tamano(String descripcion, int recargo) {
        this.descripcion = descripcion;
        this.recargo = recargo;
    }

    public int getRecargo() {
        return recargo;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}