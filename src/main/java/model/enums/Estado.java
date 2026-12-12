package model.enums;


public enum Estado {
    REGISTRADA("Registrada"),
    EN_ATENCION("En atención"),
    FINALIZADA("Finalizada");

    private final String descripcion;

    Estado(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Devuelve el estado que sigue en el flujo. */
    public Estado siguiente() {
        if (this == FINALIZADA) {
            throw new IllegalStateException("La orden ya está finalizada.");
        }
        return values()[ordinal() + 1];   // REGISTRADA -> EN_ATENCION -> FINALIZADA
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
