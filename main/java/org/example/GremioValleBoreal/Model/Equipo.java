package org.example.GremioValleBoreal.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Equipo {

    public static final int MaxAventureros = 4;

    private int id;
    private String nombre;
    private String misionAsignada;
    private String rangoMision;
    private List<Aventurero> aventureros;

    public Equipo(List<Aventurero> aventureros) {
        this.aventureros = new ArrayList<>();
    }

    public Equipo(String nombre, String misionAsignada, String rangoMision, List<Aventurero> aventureros) {
        this.aventureros = new ArrayList<>();
        setNombre(nombre);
        setMisionAsignada(misionAsignada);
        setRangoMision(rangoMision);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre del equipo no puede estar vacio");
        }
        this.nombre = nombre.trim();
    }

    public String getMisionAsignada() {
        return misionAsignada;
    }

    public void setMisionAsignada(String misionAsignada) {
        if(misionAsignada == null || misionAsignada.isBlank()){
            throw new IllegalArgumentException("La mision asignada no puede estar vacio");
        }
        this.misionAsignada = misionAsignada.trim();
    }

    public String getRangoMision() {
        return rangoMision;
    }

    public void setRangoMision(String rangoMision) {
        if(rangoMision == null || rangoMision.isBlank()){
            throw new IllegalArgumentException("El rando de la mision no puede estar vacio");
        }
        String r = rangoMision.trim().toUpperCase();
        if(!r.equals("D") && !r.equals("C") && !r.equals("B") && !r.equals("A") && !r.equals("S")){
            throw new IllegalArgumentException("El rango de mision debe ser D,C,B,A o S");
        }
        this.rangoMision = r;
    }

    public List<Aventurero> getAventureros() {
        return aventureros;
    }

    public void setAventureros(List<Aventurero> aventureros) {
        this.aventureros = aventureros;
    }

    @Override
    public String toString() {
        return nombre + "("+ rangoMision +")";
    }
}