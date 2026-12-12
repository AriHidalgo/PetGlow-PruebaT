package model;

public class Tutor {
    private String codigo;
    private String nombre;
    private String telefono;
    private int cantidadOrdenes;

    protected Tutor() {}

    public Tutor(String codigo, String nombre, String telefono) {
        setCodigo(codigo);
        setNombre(nombre);
        setTelefono(telefono);
        this.cantidadOrdenes= 0;
    }


    public String getCodigo() {return codigo;}
    public void setCodigo(String codigo) {
        if(codigo == null || codigo.trim().isEmpty()){
            throw new IllegalArgumentException("El codigo no puede estar vacio.");
        }
        codigo = codigo.trim().toUpperCase();
        if(!codigo.matches("T-\\d{3}")){
            throw new IllegalArgumentException("Codigo de tutor debe tener formato T-001.");
        }
        this.codigo = codigo;
    }

    public String getNombre() {return nombre;}
    public void setNombre(String nombre){
        if(nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {return telefono;}
    public void setTelefono(String telefono) {
        if(telefono == null || telefono.trim().isEmpty()){
            throw new IllegalArgumentException("El telefono no puede estar vacio.");
        }
        telefono = telefono.trim();
        if(!telefono.matches("\\d{9}")){
            throw  new IllegalArgumentException("El telefono debe tener 9 digitos");
        }
        this.telefono = telefono;
    }

    public int getCantidadOrdenes() {return cantidadOrdenes;}
    public void agregarOrden(){
        cantidadOrdenes++;
    }
    public void quitarOrden(){
        if(cantidadOrdenes > 0){
            cantidadOrdenes--;
        }
    }

    @Override
    public String toString() {return codigo + " - " + nombre  + "( Cant.Ord: " + cantidadOrdenes + ")";}
}
