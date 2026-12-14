package org.example.GremioValleBoreal.DAO;

import org.example.GremioValleBoreal.Model.Equipo;
import org.example.GremioValleBoreal.bbdd.ConexionBD;
import org.example.GremioValleBoreal.bbdd.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO{

    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {
        List<Equipo> equipos = new ArrayList<>();
        String sql = "SELECT id, nombre, mision_asignada, rango_mision FROM equipo ORDER BY id";

        try(
            Connection connection = ConexionBD.obtenerConexion();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            ResultSet resultSet = preparedStatement.executeQuery();
        ) {
            while(resultSet.next()) {
                Equipo equipo = new Equipo(
                        resultSet.getString("nombre"),
                        resultSet.getString("mision_asignada"),
                        resultSet.getString("rango_mision"),
                        new ArrayList<>()
                );
                equipo.setId(resultSet.getInt("id"));
                equipos.add(equipo);
            }
        }catch (SQLException e) {
            throw new PersistenciaException("Error al ejecutar la consulta de lectura de equipos", e);
        }
        return equipos;
    }

    @Override
    public Equipo buscarPorid(int id) throws PersistenciaException {
        String sql = "SELECT id, nombre, mision_asignada, rango_mision FROM equipo WHERE id = ?";

        try(

                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);

        ) {
            preparedStatement.setInt(1, id);
            try(ResultSet resultSet = preparedStatement.executeQuery()){
                if(resultSet.next()){
                    Equipo equipo = new Equipo(
                            resultSet.getString("nombre"),
                            resultSet.getString("mision_asignada"),
                            resultSet.getString("rango_mision"),
                            new ArrayList<>()
                    );
                    equipo.setId(resultSet.getInt("id"));
                    return equipo;
                }
            }
        } catch (SQLException e){
            throw new PersistenciaException("Error al buscar el equipo por ID");
        }
        return null;
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo (nombre, mision_asignada, rango_mision) VALUES (?,?,?)";

        try (

                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);

        ) {
            preparedStatement.setString(1, equipo.getNombre());
            preparedStatement.setString(2, equipo.getMisionAsignada());
            preparedStatement.setString(3, equipo.getRangoMision());
            preparedStatement.executeQuery();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al ejecutar la consulta de creacion de equipos", e);
        }

    }
}
