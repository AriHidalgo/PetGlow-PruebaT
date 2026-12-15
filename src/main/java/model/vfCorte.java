package model;

import model.enums.Accesorio;
import model.enums.NivelEnredos;
import model.enums.TipoCorte;

public class vfCorte extends OrdenAtencion {

    private static final double PRECIO_BASE = 24000;
    private static final double EXTRA_ESTILO = 8000;
    private static final int LARGO_MINIMO = 1;
    private static final int LARGO_MAXIMO = 15;

    private TipoCorte tipoCorte;
    private NivelEnredos nivelEnredos;
    private int largoPeloCm;
    private Accesorio accesorio;

    public Corte(String codigo, Mascota mascota, TipoCorte tipoCorte,
                 NivelEnredos nivelEnredos, int largoPeloCm, Accesorio accesorio) {
        super(codigo, mascota);
        setTipoCorte(tipoCorte);
        setNivelEnredos(nivelEnredos);
        setLargoPeloCm(largoPeloCm);
        setAccesorio(accesorio);
    }

    @Override
    public double CalcularPrecioBase() {
        double precio = PRECIO_BASE;
        if(tipoCorte == TipoCorte.ESTILO){
            precio += EXTRA_ESTILO;
        }
        precio += getMascota().getTamano().getRecargo();
        return precio;
    }

    @Override
    public String getTipo() {
        return "Corte";
    }

    public TipoCorte getTipoCorte() {return tipoCorte;}
    public void setTipoCorte(TipoCorte tipoCorte) {
        if(tipoCorte == null){
            throw new IllegalArgumentException("TipoCorte: debe seleccionar una opcion");
        }
        this.tipoCorte = tipoCorte;
    }

    public NivelEnredos getNivelEnredos() {return nivelEnredos;}
    public void setNivelEnredos(NivelEnredos nivelEnredos) {
        if(nivelEnredos == null){
            throw new IllegalArgumentException("NivelEnredos: debe seleccionar una opcion");
        }
        this.nivelEnredos = nivelEnredos;
    }

    public int getLargoPeloCm() {return largoPeloCm;}
    public void setLargoPeloCm(int largoPeloCm) {
        if(largoPeloCm < LARGO_MINIMO || largoPeloCm > LARGO_MAXIMO){
            throw new IllegalArgumentException("Largo de pelo: debe ser un numero");
        }
        this.largoPeloCm = largoPeloCm;
    }

    public Accesorio getAccesorio() {return accesorio;}
    public void setAccesorio(Accesorio accesorio) {
        if(accesorio == null){
            throw new IllegalArgumentException("Accesorio: debe seleccionar una opcion");
        }
        this.accesorio = accesorio;
    }
}
