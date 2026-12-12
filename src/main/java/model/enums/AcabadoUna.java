package model.enums;


public enum AcabadoUna {
    CORTE_LIMPIEZA("Corte con limpieza"),
    CORTE_LIMADO("Corte con limado");

    private final String descripcion;

    AcabadoUna(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}