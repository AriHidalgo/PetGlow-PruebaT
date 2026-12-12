package model.enums;

public enum NivelEnredos {
    LEVE("Leve"),
    MODERADO("Moderado"),
    ALTO("Alto");

    private final String descripcion;

    NivelEnredos(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
