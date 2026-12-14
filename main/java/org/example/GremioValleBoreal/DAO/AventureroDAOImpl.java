package org.example.GremioValleBoreal.DAO;

import org.example.GremioValleBoreal.Model.*;
import org.example.GremioValleBoreal.bbdd.ConexionBD;
import org.example.GremioValleBoreal.bbdd.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AventureroDAOImpl implements AventureroDAO{

    @Override
    public List<Aventurero> obtenerTodos() throws PersistenciaException {
        List<Aventurero> aventureros = new ArrayList<>();
        String sql = "SELECT a.id, a.id_tipo, a.codigo, a.nombre, a.nivel, a.puntos_vida, "+
                     "a.afinidad_elemental, a.fecha_reclutamiento, a.estado, a.equipo_id, "+
                     "a.ataque, a.arma, a.aguante, a.mana, a.enfoque, "+
                     "e.nombre AS nombre_equipo, e.mision_asignada, e.rango_mision "+
                     "FROM aventurero a "+
                     "INNER JOIN equipo e ON a.equipo_id = e.id "+
                     "ORDER BY a.id";

        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()
        ){
            while(resultSet.next()){

                Equipo equipo = new Equipo(
                        resultSet.getString("nombre_equipo"),
                        resultSet.getString("mision_asignada"),
                        resultSet.getString("rango_mision"),
                        new ArrayList<>()
                );
                equipo.setId(resultSet.getInt("equipo_id"));

                Aventurero aventurero;
                int idTipo = resultSet.getInt("id_tipo");

                if(idTipo == Mercenario.ID_TIPO){
                    Mercenario m = new Mercenario(
                            resultSet.getString("codigo"),
                            resultSet.getString("nombre"),
                            resultSet.getInt("nivel"),
                            resultSet.getInt("puntos_vida"),
                            resultSet.getString("afinidad_elemental"),
                            fechaReclutamiento,
                            estado,
                            equipo,
                            resultSet.getInt("ataque"),
                            resultSet.getString("arma")
                    );
                    m.setEstado(resultSet.getString("estado"));
                    aventurero = m;
                }else if(idTipo == Vanguardia.ID_TIPO){
                    Vanguardia v = new Vanguardia(
                            resultSet.getString("codigo"),
                            resultSet.getString("nombre"),
                            resultSet.getInt("nivel"),
                            resultSet.getInt("puntos_vida"),
                            resultSet.getString("afinidad_elemental"),
                            fechaReclutamiento,
                            estado,
                            equipo,
                            resultSet.getInt("aguante"),
                            resultSet.getString("armadura")
                    );
                    v.setEstado(resultSet.getString("estado"));
                    aventurero = v;
                }else if(idTipo == Soporte.ID_TIPO){
                    Soporte s = new Soporte(
                            resultSet.getString("codigo"),
                            resultSet.getString("nombre"),
                            resultSet.getInt("nivel"),
                            resultSet.getInt("puntos_vida"),
                            resultSet.getString("afinidad_elemental"),
                            fechaReclutamiento,
                            estado,
                            equipo,
                            resultSet.getInt("mana"),
                            resultSet.getString("enfoque")
                    );
                    s.setEstado(resultSet.getString("estado"));
                    aventurero = s;
                }

                aventurero.setId(resultSet.getInt("id"));
                aventureros.add(aventurero);

            }
        }catch(SQLException e){
            throw new PersistenciaException("Error a ejecutar la consua de lectura aventureros");
        }
        return List.of();
    }

    @Override
    public void insertar(Aventurero aventurero) throws PersistenciaException {
        if(aventurero == null || aventurero.getEquipo() == null) {
            throw new PersistenciaException("Debe indicar un aventurero y un equipo valido");
        }

        String sql

    }

    @Override
    public void actualizar(Aventurero aventurero) throws PersistenciaException {

        if(aventurero == null || aventurero.getEquipo() == null){
            throw new PersistenciaException("Debe indicar un aventurero y un equipo valido");
        }

        Aventurero actual = buscarPorId(aventurero.getId());
        if(actual == null) {
            throw new PersistenciaException("No se encontro el aventurero a actualizar");
        }
        if(Aventurero.ESTADO_EN_RECUPERACION.equals(actual.getEstado())){
            throw new PersistenciaException("No se puede editar un aventurero en estado En recuperacion");
        }

        String sql = "UPDATE aventurero SET nombre = ?, nivel = ?, puntos_vida = ?, " +
                     "afinidad_elemental = ?, fecha_reclutamiento = ?, equipo_id = ? "+
                     "ataque = ?, arma = ?, aguante = ?, armadura = ?, mana = ?, enfoque = ? " +
                     "WHERE id = ?";
        try (Connection connection = ConexionBD.obtenerConexion()){
            if(actual.getEquipo().getId() != aventurero.getEquipo().getId()){
                validarCupoEquipo(connection, aventurero.getEquipo().getId());
                validarLimitePorTipoEnEquipo(connection, aventurero.getEquipo().getId());
            }

            try(PreparedStatement preparedStatement = connection.prepareStatement(sql)){
                preparedStatement.setString(1,aventurero.getNombre());
                preparedStatement.setInt(2,aventurero.getNivel());
                preparedStatement.setInt(3,aventurero.getPuntosVida());
                preparedStatement.setString(4,aventurero.getAfinidadElemental());
                preparedStatement.setInt(5, Date.valueOf(aventurero.getFechaReclutamiento()));
                preparedStatement.setString(6,aventurero.getEquipo().getId());
            }
        }
    }

    @Override
    public void avanzarEstado(int id) throws PersistenciaException {

    }

    @Override
    public void eliminar(int id) throws PersistenciaException {

    }
}
