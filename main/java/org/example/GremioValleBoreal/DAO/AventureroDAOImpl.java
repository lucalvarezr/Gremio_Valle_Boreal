package com.example.gremiovalleboreal.dao;

import com.example.gremiovalleboreal.bbdd.ConexionBD;
import com.example.gremiovalleboreal.bbdd.PersistenciaException;
import com.example.gremiovalleboreal.model.Aventurero;
import com.example.gremiovalleboreal.model.Equipo;
import com.example.gremiovalleboreal.model.Mercenario;
import com.example.gremiovalleboreal.model.Soporte;
import com.example.gremiovalleboreal.model.Vanguardia;
import org.example.GremioValleBoreal.DAO.AventureroDAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AventureroDAOImpl implements AventureroDAO {

    @Override
    public List<Aventurero> obtenerTodos() throws PersistenciaException {
        List<Aventurero> aventureros = new ArrayList<>();

        String sql = "SELECT a.id, a.id_tipo, a.codigo, a.nombre, a.nivel, a.puntos_vida, " +
                "a.afinidad_elemental, a.fecha_reclutamiento, a.estado, a.equipo_id, " +
                "a.ataque, a.arma, a.aguante, a.armadura, a.mana, a.enfoque, " +
                "e.nombre AS nombre_equipo, e.mision_asignada, e.rango_mision " +
                "FROM aventurero a " +
                "INNER JOIN equipo e ON a.equipo_id = e.id " +
                "ORDER BY a.id";

        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()
        ) {
            while (resultSet.next()) {
                Equipo equipo = new Equipo(
                        resultSet.getString("nombre_equipo"),
                        resultSet.getString("mision_asignada"),
                        resultSet.getString("rango_mision")
                );
                equipo.setId(resultSet.getInt("equipo_id"));

                Aventurero aventurero;
                int idTipo = resultSet.getInt("id_tipo");

                if (idTipo == Mercenario.ID_TIPO) {
                    Mercenario m = new Mercenario(
                            resultSet.getString("codigo"),
                            resultSet.getString("nombre"),
                            resultSet.getInt("nivel"),
                            resultSet.getInt("puntos_vida"),
                            resultSet.getString("afinidad_elemental"),
                            resultSet.getDate("fecha_reclutamiento").toLocalDate(),
                            equipo,
                            resultSet.getInt("ataque"),
                            resultSet.getString("arma")
                    );
                    m.setEstado(resultSet.getString("estado"));
                    aventurero = m;
                } else if (idTipo == Vanguardia.ID_TIPO) {
                    Vanguardia v = new Vanguardia(
                            resultSet.getString("codigo"),
                            resultSet.getString("nombre"),
                            resultSet.getInt("nivel"),
                            resultSet.getInt("puntos_vida"),
                            resultSet.getString("afinidad_elemental"),
                            resultSet.getDate("fecha_reclutamiento").toLocalDate(),
                            equipo,
                            resultSet.getInt("aguante"),
                            resultSet.getString("armadura")
                    );
                    v.setEstado(resultSet.getString("estado"));
                    aventurero = v;
                } else {
                    Soporte s = new Soporte(
                            resultSet.getString("codigo"),
                            resultSet.getString("nombre"),
                            resultSet.getInt("nivel"),
                            resultSet.getInt("puntos_vida"),
                            resultSet.getString("afinidad_elemental"),
                            resultSet.getDate("fecha_reclutamiento").toLocalDate(),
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
        } catch (SQLException e) {
            throw new PersistenciaException("Error al ejecutar la consulta de lectura de aventureros", e);
        }
        return aventureros;
    }

    @Override
    public void insertar(Aventurero aventurero) throws PersistenciaException {
        if (aventurero == null || aventurero.getEquipo() == null) {
            throw new PersistenciaException("Debe indicar un aventurero y un equipo válido.");
        }

        String sql = "INSERT INTO aventurero (id_tipo, codigo, nombre, nivel, puntos_vida, " +
                "afinidad_elemental, fecha_reclutamiento, estado, equipo_id, " +
                "ataque, arma, aguante, armadura, mana, enfoque) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = ConexionBD.obtenerConexion()) {
            validarCupoEquipo(connection, aventurero.getEquipo().getId());
            validarLimitePorTipoEnEquipo(connection, aventurero, aventurero.getEquipo().getId());

            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(2, aventurero.getCodigo());
                preparedStatement.setString(3, aventurero.getNombre());
                preparedStatement.setInt(4, aventurero.getNivel());
                preparedStatement.setInt(5, aventurero.getPuntosVida());
                preparedStatement.setString(6, aventurero.getAfinidadElemental());
                preparedStatement.setDate(7, Date.valueOf(aventurero.getFechaReclutamiento()));
                preparedStatement.setString(8, Aventurero.ESTADO_RECLUTADO);
                preparedStatement.setInt(9, aventurero.getEquipo().getId());

                if (aventurero instanceof Mercenario) {
                    Mercenario m = (Mercenario) aventurero;
                    preparedStatement.setInt(1, Mercenario.ID_TIPO);
                    preparedStatement.setInt(10, m.getAtaque());
                    preparedStatement.setString(11, m.getArma());
                    preparedStatement.setNull(12, Types.INTEGER);
                    preparedStatement.setNull(13, Types.VARCHAR);
                    preparedStatement.setNull(14, Types.INTEGER);
                    preparedStatement.setNull(15, Types.VARCHAR);
                } else if (aventurero instanceof Vanguardia) {
                    Vanguardia v = (Vanguardia) aventurero;
                    preparedStatement.setInt(1, Vanguardia.ID_TIPO);
                    preparedStatement.setNull(10, Types.INTEGER);
                    preparedStatement.setNull(11, Types.VARCHAR);
                    preparedStatement.setInt(12, v.getAguante());
                    preparedStatement.setString(13, v.getArmadura());
                    preparedStatement.setNull(14, Types.INTEGER);
                    preparedStatement.setNull(15, Types.VARCHAR);
                } else if (aventurero instanceof Soporte) {
                    Soporte s = (Soporte) aventurero;
                    preparedStatement.setInt(1, Soporte.ID_TIPO);
                    preparedStatement.setNull(10, Types.INTEGER);
                    preparedStatement.setNull(11, Types.VARCHAR);
                    preparedStatement.setNull(12, Types.INTEGER);
                    preparedStatement.setNull(13, Types.VARCHAR);
                    preparedStatement.setInt(14, s.getMana());
                    preparedStatement.setString(15, s.getEnfoque());
                } else {
                    throw new PersistenciaException("Tipo de aventurero no soportado.");
                }

                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al ejecutar la consulta de creación de aventurero", e);
        }
    }

    @Override
    public void actualizar(Aventurero aventurero) throws PersistenciaException {
        if (aventurero == null || aventurero.getEquipo() == null) {
            throw new PersistenciaException("Debe indicar un aventurero y un equipo válido.");
        }

        Aventurero actual = buscarPorId(aventurero.getId());
        if (actual == null) {
            throw new PersistenciaException("No se encontró el aventurero a actualizar.");
        }
        if (Aventurero.ESTADO_EN_RECUPERACION.equals(actual.getEstado())) {
            throw new PersistenciaException("Regla R1: no se puede editar un aventurero en estado En recuperación.");
        }

        String sql = "UPDATE aventurero SET nombre = ?, nivel = ?, puntos_vida = ?, " +
                "afinidad_elemental = ?, fecha_reclutamiento = ?, equipo_id = ?, " +
                "ataque = ?, arma = ?, aguante = ?, armadura = ?, mana = ?, enfoque = ? " +
                "WHERE id = ?";

        try (Connection connection = ConexionBD.obtenerConexion()) {
            if (actual.getEquipo().getId() != aventurero.getEquipo().getId()) {
                validarCupoEquipo(connection, aventurero.getEquipo().getId());
                validarLimitePorTipoEnEquipo(connection, aventurero, aventurero.getEquipo().getId());
            }

            try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
                preparedStatement.setString(1, aventurero.getNombre());
                preparedStatement.setInt(2, aventurero.getNivel());
                preparedStatement.setInt(3, aventurero.getPuntosVida());
                preparedStatement.setString(4, aventurero.getAfinidadElemental());
                preparedStatement.setDate(5, Date.valueOf(aventurero.getFechaReclutamiento()));
                preparedStatement.setInt(6, aventurero.getEquipo().getId());

                if (aventurero instanceof Mercenario) {
                    Mercenario m = (Mercenario) aventurero;
                    preparedStatement.setInt(7, m.getAtaque());
                    preparedStatement.setString(8, m.getArma());
                    preparedStatement.setNull(9, Types.INTEGER);
                    preparedStatement.setNull(10, Types.VARCHAR);
                    preparedStatement.setNull(11, Types.INTEGER);
                    preparedStatement.setNull(12, Types.VARCHAR);
                } else if (aventurero instanceof Vanguardia) {
                    Vanguardia v = (Vanguardia) aventurero;
                    preparedStatement.setNull(7, Types.INTEGER);
                    preparedStatement.setNull(8, Types.VARCHAR);
                    preparedStatement.setInt(9, v.getAguante());
                    preparedStatement.setString(10, v.getArmadura());
                    preparedStatement.setNull(11, Types.INTEGER);
                    preparedStatement.setNull(12, Types.VARCHAR);
                } else if (aventurero instanceof Soporte) {
                    Soporte s = (Soporte) aventurero;
                    preparedStatement.setNull(7, Types.INTEGER);
                    preparedStatement.setNull(8, Types.VARCHAR);
                    preparedStatement.setNull(9, Types.INTEGER);
                    preparedStatement.setNull(10, Types.VARCHAR);
                    preparedStatement.setInt(11, s.getMana());
                    preparedStatement.setString(12, s.getEnfoque());
                } else {
                    throw new PersistenciaException("Tipo de aventurero no soportado.");
                }

                preparedStatement.setInt(13, aventurero.getId());
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al ejecutar la consulta de actualizar un aventurero", e);
        }
    }

    @Override
    public void avanzarEstado(int id) throws PersistenciaException {
        Aventurero actual = buscarPorId(id);
        if (actual == null) {
            throw new PersistenciaException("No se encontró el aventurero seleccionado.");
        }

        String siguienteEstado = obtenerSiguienteEstado(actual.getEstado());
        if (siguienteEstado == null) {
            throw new PersistenciaException("Regla R1: el aventurero ya está en el último estado (En recuperación).");
        }

        String sql = "UPDATE aventurero SET estado = ? WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, siguienteEstado);
            preparedStatement.setInt(2, id);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al avanzar el estado del aventurero", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        Aventurero actual = buscarPorId(id);
        if (actual == null) {
            throw new PersistenciaException("No se encontró el aventurero a eliminar.");
        }
        if (Aventurero.ESTADO_EN_RECUPERACION.equals(actual.getEstado())) {
            throw new PersistenciaException("Regla R1: no se puede eliminar un aventurero en estado En recuperación.");
        }

        String sql = "DELETE FROM aventurero WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al ejecutar la consulta de eliminar un aventurero", e);
        }
    }

    private Aventurero buscarPorId(int id) throws PersistenciaException {
        for (Aventurero a : obtenerTodos()) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    private String obtenerSiguienteEstado(String estadoActual) {
        if (Aventurero.ESTADO_RECLUTADO.equals(estadoActual)) {
            return Aventurero.ESTADO_DISPONIBLE;
        }
        if (Aventurero.ESTADO_DISPONIBLE.equals(estadoActual)) {
            return Aventurero.ESTADO_EN_MISION;
        }
        if (Aventurero.ESTADO_EN_MISION.equals(estadoActual)) {
            return Aventurero.ESTADO_EN_RECUPERACION;
        }
        return null;
    }

    private void validarCupoEquipo(Connection connection, int equipoId) throws SQLException, PersistenciaException {
        String sql = "SELECT COUNT(*) FROM aventurero WHERE equipo_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= Equipo.MAX_AVENTUREROS) {
                    throw new PersistenciaException("El equipo ya alcanzó el máximo de " + Equipo.MAX_AVENTUREROS + " aventureros.");
                }
            }
        }
    }

    private void validarLimitePorTipoEnEquipo(Connection connection, Aventurero aventurero, int equipoId)
            throws SQLException, PersistenciaException {
        int idTipo = aventurero.getIdTipo();
        int maxPermitido;
        if (idTipo == Mercenario.ID_TIPO) {
            maxPermitido = Mercenario.MAX_NO_ULTIMO_ESTADO;
        } else if (idTipo == Vanguardia.ID_TIPO) {
            maxPermitido = Vanguardia.MAX_NO_ULTIMO_ESTADO;
        } else {
            maxPermitido = Soporte.MAX_NO_ULTIMO_ESTADO;
        }

        String sql = "SELECT COUNT(*) FROM aventurero WHERE equipo_id = ? AND id_tipo = ? AND estado <> ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            ps.setInt(2, idTipo);
            ps.setString(3, Aventurero.ESTADO_EN_RECUPERACION);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= maxPermitido) {
                    throw new PersistenciaException("Se alcanzó el límite permitido de " + aventurero.getTipo()
                            + " en estados previos a En recuperación dentro de este equipo.");
                }
            }
        }
    }
}