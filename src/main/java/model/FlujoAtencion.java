package model;

import model.enums.Estado;

public interface FlujoAtencion {
    void avanzarEstado();
    Estado getEstado();
    boolean estaFinalizada();
}
