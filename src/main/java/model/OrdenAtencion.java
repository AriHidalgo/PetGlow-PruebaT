package model;

import model.enums.Estado;

import java.nio.charset.StandardCharsets;

public abstract class OrdenAtencion implements FlujoAtencion{

    private static final int MINIMO_ORDENES_DESCUENTO = 3;
    private static final double DESCUENTO = 0.10;

    private String codigo;
    private Mascota mascota;
    private Estado estado;

    public OrdenAtencion() {
    }

    public OrdenAtencion(String codigo, Mascota mascota) {
        setCodigo(codigo);
        setMascota(mascota);
        this.estado = Estado.REGISTRADA;
    }

    public abstract double CalcularPrecioBase();

    public abstract String getTipo();


    public double CalcularPrecioFinal(){
        double precio = CalcularPrecioBase();
        if(mascota.getTutor().getCantidadOrdenes() >= MINIMO_ORDENES_DESCUENTO){
            precio = precio *(1-DESCUENTO);
        }
        return precio;
    }



    public String getCodigo() {return codigo;}
    private void setCodigo(String codigo) {
        if(codigo==null || codigo.trim().isEmpty()){
            throw new IllegalArgumentException("Codigo de orden; no puede estar vacio");
        }
        codigo=codigo.trim().toUpperCase();
        if(!codigo.matches("PG-\\d{4}")){
            throw new IllegalArgumentException("Codigo de ordenn debe tener formato: PG-001");
        }
        this.codigo = codigo;
    }

    public Mascota getMascota() {return mascota;}
    public void setMascota(Mascota mascota) {
        if(mascota==null){
            throw new IllegalArgumentException("Mascota no puede estar vacia");
        }
        this.mascota = mascota;
    }


    public void setEstado(Estado estado) {
        if(estado==null){
            throw new IllegalArgumentException("Estado no puede estar vacia");
        }
        this.estado = estado;
    }
    @Override
    public Estado getEstado() {return estado;}

    @Override
    public void avanzarEstado(){
        estado = estado.siguiente();
    }

    @Override
    public boolean estaFinalizada() {
        return estado == Estado.FINALIZADA;
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo();
    }

}
