package model.enums;

public enum TipoCorte {
    SANITARIO("Sanitario"),
    ESTILO("De estilo");

    private final String descripcion;

    TipoCorte(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
