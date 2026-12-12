package model.enums;

public enum Accesorio {
    NINGUNO("Ninguno"),
    MONO("Moño"),
    PANOLETA("Pañoleta");

    private final String descripcion;

    Accesorio(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
