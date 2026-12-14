package org.example.GremioValleBoreal.DAO;

import org.example.GremioValleBoreal.Model.Aventurero;
import org.example.GremioValleBoreal.bbdd.PersistenciaException;

import java.lang.classfile.ClassFile;
import java.util.List;

public interface AventureroDAO {

    List<Aventurero> obtenerTodos() throws PersistenciaException;

    void insertar(Aventurero aventurero) throws PersistenciaException;
    void actualizar(Aventurero aventurero) throws PersistenciaException;
    void avanzarEstado(int id) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;

}
