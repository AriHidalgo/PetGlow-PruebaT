package model.enums;


public enum TipoShampoo {
    ESTANDAR("Estándar"),
    PIEL_SENSIBLE("Piel sensible");

    private final String descripcion;

    TipoShampoo(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}