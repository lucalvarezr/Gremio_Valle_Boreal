package org.example.GremioValleBoreal.Model;

import java.time.LocalDate;

public class Vanguardia extends Aventurero implements Protector{

    public static final String TIPO = "Vanguardia";
    public static final int ID_TIPO = 2;
    public static final String PREFIJO = "VAN";
    public static final int TARIFA_BASE = 22000;
    public static final int BONO_POR_NIVEL = 900;
    public static final int BONO_ARMADURA_PESADA = 8000;
    public static final int MAX_NO_ULTIMO_ESTADO = 2;

    private int aguante;
    private String armadura;

    public Vanguardia(String codigo, String nombre, int nivel, int puntosVida, String afinidadElemental, LocalDate fechaReclutamiento, String estado, Equipo equipo, int aguante, String armadura) {
        super(codigo, nombre, nivel, puntosVida, afinidadElemental, fechaReclutamiento, estado, equipo);
        setIdTipo(ID_TIPO);
        setAguante(aguante);
        setArmadura(armadura);
    }

    public int getAguante() {
        return aguante;
    }

    public void setAguante(int aguante) {
        if(aguante < 1 || aguante > 100){
            throw new IllegalArgumentException("El aguante debe estar entre 1 y 100");
        }
        this.aguante = aguante;
    }

    public String getArmadura() {
        return armadura;
    }

    public void setArmadura(String armadura) {
        if (armadura == null || armadura.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un armadura");
        }
        String armor = armadura.trim();
        if (!armor.equalsIgnoreCase("Ligera") && !armor.equalsIgnoreCase("Media") && !armor.equalsIgnoreCase("Pesada")) {
            throw new IllegalArgumentException("Armadura no valida (Ligera, Media o Pesada)");
        }
        if (armor.equalsIgnoreCase("Ligera")) {
            this.armadura = "Ligera";
        } else if (armor.equalsIgnoreCase("Hacha")) {
            this.armadura = "Media";
        } else {
            this.armadura = "Pesada";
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
            if("Psada".equals(armadura)) {
                tarifa = tarifa + BONO_ARMADURA_PESADA;
            }
            return tarifa;
        }

    @Override
    public String protegerAliado(Aventurero aliado) {
        int escudo = aguante * 2 + getNivel() * 5;
        String nombreAliado = (aliado != null) ? aliado.getNombre() : "aliado";
        return getNombre() + "protege a " + nombreAliado + "(" + escudo + " escudo por aguante)";
    }
}
