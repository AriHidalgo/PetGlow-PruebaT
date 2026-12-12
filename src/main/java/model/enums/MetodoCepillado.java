package model.enums;

public enum MetodoCepillado {
    CEPILLO("Con cepillo"),
    DEDAL("Con dedal");

    private final String descripcion;

    MetodoCepillado(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
