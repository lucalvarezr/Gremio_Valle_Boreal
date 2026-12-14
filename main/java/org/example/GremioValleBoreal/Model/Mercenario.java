package org.example.GremioValleBoreal.Model;

import java.time.LocalDate;

public class Mercenario extends Aventurero{

    public static final String TIPO = "Mercenario";
    public static final int ID_TIPO = 1;
    public static final String PREFIJO = "MER";
    public static final int TARIFA_BASE = 20000;
    public static final int BONO_POR_NIVEL = 1000;
    public static final int BONO_ATAQUE_ALTO = 5000;
    public static final int MAX_NO_ULTIMO_ESTADO = 3;

    private int ataque;
    private String arma;

    public Mercenario(String codigo, String nombre, int nivel, int puntosVida, String afinidadElemental, LocalDate fechaReclutamiento, String estado, Equipo equipo, int ataque, String arma) {
        super(codigo, nombre, nivel, puntosVida, afinidadElemental, fechaReclutamiento, estado, equipo);
        setIdTipo(ID_TIPO);
        setAtaque(ataque);
        setArma(arma);
    }

    public int getAtaque() {
        return ataque;
    }

    public void setAtaque(int ataque) {
        if(ataque < 1 || ataque > 100){
            throw new IllegalArgumentException("El ataque debe estar entre 1 y 100");
        }
        this.ataque = ataque;
    }

    public String getArma() {
        return arma;
    }

    public void setArma(String arma) {
        if(arma == null || arma.isBlank()){
            throw new IllegalArgumentException("Debe seleccionar un arma");
        }
        String weapon = arma.trim();
        if(!weapon.equalsIgnoreCase("Espada grande") && !weapon.equalsIgnoreCase("Pistola") && !weapon.equalsIgnoreCase("Hacha")){
            throw new IllegalArgumentException("Arma no valida (Espada grande, Pistola o Hacha)");
        }
        if(weapon.equalsIgnoreCase("Espada grande")){
            this.arma = "Espada grande";
        }else if(weapon.equalsIgnoreCase("Pistola")){
            this.arma = "Pistola";
        }else{
            this.arma = "Hacha";
        }
    }

    @Override
    public String getTipo() {
        return "";
    }

    @Override
    public String getPrefijo() {
        return "";
    }

    @Override
    public double calcularTarifaContratacion() {
        double tarifa = TARIFA_BASE + (BONO_POR_NIVEL * getNivel());
        if(ataque > 80) {
            tarifa = tarifa + BONO_ATAQUE_ALTO;
        }
        return tarifa;
    }

}
