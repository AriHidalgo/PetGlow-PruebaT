package model;

import model.enums.TipoSecado;
import model.enums.TipoShampoo;

public class Bano extends OrdenAtencion{

    private static final double PRECIO_BASE = 20000;
    private static final double EXTRA_PIEL_SENSIBLE = 5000;

    private TipoShampoo tipoShampoo;
    private TipoSecado tipoSecado;
    private boolean incluyePerfume;
    private boolean incluyeDeslanado;


    public Bano(String codigo, Mascota mascota, TipoShampoo tipoShampoo,
                TipoSecado tipoSecado, boolean incluyePerfume, boolean incluyeDeslanado) {
        super(codigo, mascota);
        setTipoShampoo(tipoShampoo);
        setTipoSecado(tipoSecado);
        setIncluyePerfume(incluyePerfume);
        setIncluyeDeslanado(incluyeDeslanado);
    }


    @Override
    public double CalcularPrecioBase(){
        double precio = PRECIO_BASE;
        if(tipoShampoo == TipoShampoo.PIEL_SENSIBLE){
            precio += EXTRA_PIEL_SENSIBLE;
        }
        precio += getMascota().getTamano().getRecargo();
        return precio;
    }

    @Override
    public String getTipo(){
        return "Baño";
    }

    public TipoSecado getTipoSecado() {return tipoSecado;}
    public void setTipoSecado(TipoSecado tipoSecado) {
        if(tipoSecado == null){
            throw new IllegalArgumentException("Tipo Secado: debe seleccionar una opcion");
        }
        this.tipoSecado = tipoSecado;
    }

    public TipoShampoo getTipoShampoo() {return tipoShampoo;}
    public void setTipoShampoo(TipoShampoo tipoShampoo) {
        if(tipoShampoo == null){
            throw new IllegalArgumentException("Tipo Shampoo: debe seleccionar una opcion");
        }
        this.tipoShampoo = tipoShampoo;
    }

    public boolean isIncluyePerfume() {return incluyePerfume;}
    public void setIncluyePerfume(boolean incluyePerfume) {
        this.incluyePerfume = incluyePerfume;
    }

    public boolean isIncluyeDeslanado() {return incluyeDeslanado;}
    public void setIncluyeDeslanado(boolean incluyeDeslanado) {
        this.incluyeDeslanado = incluyeDeslanado;
    }
}
