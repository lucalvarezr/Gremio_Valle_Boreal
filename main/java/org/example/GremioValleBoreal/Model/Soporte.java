package org.example.GremioValleBoreal.Model;

import java.time.LocalDate;

public class Soporte extends Aventurero implements Protector{

    public static final String TIPO = "Soporte";
    public static final int ID_TIPO = 3;
    public static final String PREFIJO = "SUP";
    public static final int TARIFA_BASE = 15000;
    public static final int BONO_POR_NIVEL = 1200;
    public static final int BONO_ENFOQUE_MIXTO = 10000;
    public static final int MAX_NO_ULTIMO_ESTADO = 2;

    private int mana;
    private String enfoque;

    public Soporte(String codigo, String nombre, int nivel, int puntosVida, String afinidadElemental, LocalDate fechaReclutamiento, String estado, Equipo equipo, int mana, String enfoque) {
        super(codigo, nombre, nivel, puntosVida, afinidadElemental, fechaReclutamiento, estado, equipo);
        setIdTipo(ID_TIPO);
        setMana(mana);
        setEnfoque(enfoque);
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        if(mana < 10 || mana > 500) {
            throw new IllegalArgumentException("El mana debe ser entre 10 y 500");
        }
        this.mana = mana;
    }

    public String getEnfoque() {
        return enfoque;
    }

    public void setEnfoque(String enfoque) {
        if(enfoque == null || enfoque.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un enfoque");
        }
        String focus = enfoque.trim();
        if(!focus.equalsIgnoreCase("Daño") && !focus.equalsIgnoreCase("Curacion") && !focus.equalsIgnoreCase("Mixto")){
            throw new IllegalArgumentException("Enfoque no valido (Daño, Curacion o Mixto)");
        }
        if(focus.equalsIgnoreCase("Daño")){
            this.enfoque = "Daño";
        }
        if(focus.equalsIgnoreCase("Curacion")){
            this.enfoque = "Curacion";
        }
        else{
            this.enfoque = "Mixto";
        }

    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public double calcularTarifaContratacion() {
        double tarifa = TARIFA_BASE + (BONO_POR_NIVEL * getNivel());
        if("Mixto".equals(enfoque)){
            tarifa = tarifa + BONO_ENFOQUE_MIXTO;
        }
        return tarifa;
    }

    @Override
    public String protegerAliado(Aventurero aliado) {
        int escudo = mana / 2 + getNivel() * 4;
        String nombreAliado = (aliado != null) ? aliado.getNombre() : "aliado";
        return getNombre() + " protege a " + nombreAliado + "(" + escudo + " escudo por mana)";
    }
}
