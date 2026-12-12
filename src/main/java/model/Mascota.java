package model;

import model.enums.Tamano;

public class Mascota {

    private static final int EDAD_MINIMA = 0;
    private static final int EDAD_MAXIMA = 25;
    private static final int MAX_CONDICION = 200;

    private int id;
    private String nombreMascota;
    private String raza;
    private Tamano tamano;
    private int edadAnios;
    private String condicionSalud;
    private boolean requiereCuidado;
    private Tutor tutor;

    protected Mascota(){}


    public Mascota(String nombreMascota, String raza, Tamano tamano, int edadAnios,
                   String condicionSalud, boolean requiereCuidado, Tutor tutor) {
        setNombreMascota(nombreMascota);
        setRaza(raza);
        setTamano(tamano);
        setEdadAnios(edadAnios);
        setCondicionSalud(condicionSalud);
        setRequiereCuidado(requiereCuidado);
        setTutor(tutor);
    }public Mascota(int id, Tutor tutor, boolean requiereCuidado, String condicionSalud, int edadAnios, Tamano tamano, String raza, String nombreMascota) {
        setId(id);
        setTutor(tutor);
        setRequiereCuidado(requiereCuidado);
        setCondicionSalud(condicionSalud);
        setEdadAnios(edadAnios);
        setTamano(tamano);
        setRaza(raza);
        setNombreMascota(nombreMascota);
    }

    public int getId(){return id;}
    public void setId(int id){this.id=id;}

    public String getNombreMascota(){return nombreMascota;}
    public void setNombreMascota(String nombre){
        if(nombre==null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        this.nombreMascota = nombre.trim();
    }

    public String getRaza(){return raza;}
    public void setRaza(String raza){
        if(raza==null || raza.trim().isEmpty()){
            throw new IllegalArgumentException("El raza es obligatorio");
        }
        this.raza = raza.trim();
    }

    public Tamano getTamano(){return tamano;}
    public void setTamano(Tamano tamano){
        if(tamano==null){
            throw new IllegalArgumentException("Debe seleccionar una opcion");
        }
        this.tamano = tamano;
    }

    public int getEdadAnios(){return edadAnios;}
    public void setEdadAnios(int edadAnios){
        if(edadAnios < EDAD_MINIMA || edadAnios > EDAD_MAXIMA){
            throw new IllegalArgumentException("Edad debe ser un numero entero");
        }
        this.edadAnios = edadAnios;
    }

    public String getCondicionSalud() { return condicionSalud; }
    public void setCondicionSalud(String condicionSalud) {
        if (condicionSalud == null || condicionSalud.trim().isEmpty()) {
            this.condicionSalud = null;
            return;
        }
        if (condicionSalud.trim().length() > MAX_CONDICION) {
            throw new IllegalArgumentException("Condición de salud: máximo 200 caracteres.");
        }
        this.condicionSalud = condicionSalud.trim();
    }

    public boolean isRequiereCuidado(){return requiereCuidado;}
    public void setRequiereCuidado(boolean requiereCuidado){
        this.requiereCuidado = requiereCuidado;
    }

    public Tutor getTutor(){return tutor;}
    public void setTutor(Tutor tutor){
        if(tutor==null){
            throw new IllegalArgumentException("Tutor no puede estar vacia");
        }
        this.tutor = tutor;
    }

    @Override
    public String toString(){return nombreMascota + " (" + tutor.getNombre() + ")";}
}
