package org.example.GremioValleBoreal.DAO;

import org.example.GremioValleBoreal.Model.Equipo;
import org.example.GremioValleBoreal.bbdd.PersistenciaException;

import java.util.List;

public interface EquipoDAO {

    List<Equipo> obtenerTodos() throws PersistenciaException;

    Equipo buscarPorid(int id) throws PersistenciaException;

    void insertar(Equipo equipo) throws PersistenciaException;

}
