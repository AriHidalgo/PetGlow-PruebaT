package model;

import model.enums.AcabadoUna;
import model.enums.MetodoCepillado;

public class Limpieza extends OrdenAtencion {

    private static final double PRECIO_BASE = 12000;
    private static final double EXTRA_LIMADO = 3000;

    private AcabadoUna acabadoUna;
    private MetodoCepillado metodoCepillado;
    private boolean limpiezaOidos;
    private boolean limpiezaLagrimales;

    public Limpieza(String codigo, Mascota mascota, AcabadoUna acabadoUna,
                    MetodoCepillado metodoCepillado, boolean limpiezaOidos,
                    boolean limpiezaLagrimales) {
        super(codigo, mascota);
        setAcabadoUna(acabadoUna);
        setMetodoCepillado(metodoCepillado);
        setLimpiezaOidos(limpiezaOidos);
        setLimpiezaLagrimales(limpiezaLagrimales);
    }

    public AcabadoUna getAcabadoUna() {return acabadoUna;}
    public void setAcabadoUna(AcabadoUna acabadouna) {
        if(acabadouna == null){
            throw new IllegalArgumentException("Acabado uña: debe seleccionar una opcion");
        }
        this.acabadoUna = acabadouna;
    }

    public MetodoCepillado getMetodoCepillado() {return metodoCepillado;}
    public void setMetodoCepillado(MetodoCepillado metodoCepillado) {
        if(metodoCepillado == null){
            throw new IllegalArgumentException("Metodo cepillado: debe seleccionar una opcion");
        }
        this.metodoCepillado = metodoCepillado;
    }

    public boolean isLimpiezaOidos() {return limpiezaOidos;}
    public void setLimpiezaOidos(boolean limpiezaOidos) {
        this.limpiezaOidos = limpiezaOidos;
    }

    public boolean isLimpiezaLagrimales() {return limpiezaLagrimales;}
    public void setLimpiezaLagrimales(boolean limpiezaLagrimales) {
        this.limpiezaLagrimales = limpiezaLagrimales;
    }

    @Override
    public double CalcularPrecioBase() {
        double precio =  PRECIO_BASE;
        if(acabadoUna == AcabadoUna.CORTE_LIMADO){
            precio += EXTRA_LIMADO;
        }
        return precio;
    }

    @Override
    public String getTipo() {
        return "Limpieza";
    }


}
