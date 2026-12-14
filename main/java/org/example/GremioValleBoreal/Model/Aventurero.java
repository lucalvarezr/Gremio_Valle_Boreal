package org.example.GremioValleBoreal.Model;

import java.time.LocalDate;

public abstract class Aventurero {

    public static final String ESTADO_RECLUTADO = "Reclutado";
    public static final String ESTADO_DISPONIBLE = "Disponible";
    public static final String ESTADO_EN_MISION = "En mision";
    public static final String ESTADO_EN_RECUPERACION = "En recuperacion";

    private int id;
    private int idTipo;
    private String codigo;
    private String nombre;
    private int nivel;
    private int puntosVida;
    private String afinidadElemental;
    private LocalDate fechaReclutamiento;
    private String estado;
    private Equipo equipo;

    protected Aventurero(String codigo, String nombre, int nivel, int puntosVida, String afinidadElemental, LocalDate fechaReclutamiento, String estado, Equipo equipo) {
        setCodigo(codigo);
        setNombre(nombre);
        setNivel(nivel);
        setPuntosVida(puntosVida);
        setAfinidadElemental(afinidadElemental);
        setFechaReclutamiento(fechaReclutamiento);
        setEstado(estado);
        setEquipo(equipo);
        this.estado = ESTADO_RECLUTADO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(int idTipo) {
        this.idTipo = idTipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if(this.codigo != null && !this.codigo.isBlank()){
            throw new IllegalArgumentException("E codigo no se puede modificar una vez registrado");
        }
        if(codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El codigo es un campo oblligatorio");
        }
        String code = codigo.trim().toUpperCase();
        if(!code.matches("^(MER|VAN|SUP)-\\d{4}$")){
            throw new IllegalArgumentException("El codigo debe tener formato MER-0000, VAN-0000 o SUP-0000");
        }
        if(!code.startsWith(getPrefijo() + "-")){
            throw new IllegalArgumentException("El codigo para " + getTipo() + " debe comenzar con " + getPrefijo() + "-");
        }
        this.codigo = code;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no se puede estar vacio");
        }
        String name = nombre.trim();
        if(name.length() > 40) {
            throw new IllegalArgumentException("El nombre no puede superar los 40 caracteres");
        }
        this.nombre = name;
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        if(nivel < 1 || nivel > 50){
            throw new IllegalArgumentException("El nivel debe ser entre 1 y 50");
        }
        this.nivel = nivel;
    }

    public int getPuntosVida() {
        return puntosVida;
    }

    public void setPuntosVida(int puntosVida) {
        if(puntosVida < 50 || puntosVida > 2000) {
            throw new IllegalArgumentException("Los puntos de vida deben estar entre 50 y 2000");
        }
        this.puntosVida = puntosVida;
    }

    public String getAfinidadElemental() {
        return afinidadElemental;
    }

    public void setAfinidadElemental(String afinidadElemental) {
        if(afinidadElemental == null || afinidadElemental.isBlank()){
            throw new IllegalArgumentException("Debe seleccionar una afinidad elemental");
        }
        String afinidad = afinidadElemental.trim();
        if(!afinidad.equals("Fuego") && !afinidad.equals("Agua") && !afinidad.equals("Planta") && !afinidad.equals("Rayo") && !afinidad.equals("Neutro")) {
            throw new IllegalArgumentException("Afinidad elemental no vaida");
        }
        this.afinidadElemental = afinidad.substring(0, 1).toUpperCase() + afinidad.substring(1).toLowerCase();
    }

    public LocalDate getFechaReclutamiento() {
        return fechaReclutamiento;
    }

    public void setFechaReclutamiento(LocalDate fechaReclutamiento) {
        if(fechaReclutamiento == null){
            throw new IllegalArgumentException("La fecha de reclutamiento no puede estar vacia");
        }
        if(fechaReclutamiento.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("a fecha de recutamiento no puede ser posterior a hoy");
        }
        this.fechaReclutamiento = fechaReclutamiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if(estado == null || estado.isBlank()){
            throw new IllegalArgumentException("El estado no puede estar vacio");
        }
        String state = estado.trim();
        if(!state.equals(ESTADO_RECLUTADO) && !state.equals(ESTADO_DISPONIBLE) && !state.equals(ESTADO_EN_MISION) && !state.equals(ESTADO_EN_RECUPERACION)){
            throw new IllegalArgumentException("Estado no vaildo");
        }
        this.estado = estado;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        if(equipo == null) {
            throw new IllegalArgumentException("Debe asociar el aventurero a un equipo");
        }
        this.equipo = equipo;
    }

    public String getNombreEquipo(){
        if(equipo == null){
            return "";
        }
        return equipo.getNombre();
    }

    public abstract String getTipo();

    public abstract String getPrefijo();

    public abstract double calcularTarifaContratacion();

}
