package org.example.GremioValleBoreal.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    private static final String URL = "jdbc:mysql://127.0.0.1:3306/gremio_valle_boreal";
    private static final String USUARIO = "root";
    private static final String CONSTRASENA = "";

    private ConexionBD() {

    }

    public static Connection obtenerConexion() throws SQLException{
        return DriverManager.getConnection(URL, USUARIO, CONSTRASENA);
    }

}
