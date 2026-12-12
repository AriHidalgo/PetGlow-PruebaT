package model.enums;

public enum TipoSecado {
    TOALLA("Toalla"),
    SECADOR("Secador");

    private final String descripcion;

    TipoSecado(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}