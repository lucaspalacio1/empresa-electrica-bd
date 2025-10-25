package com.proyecto;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Clase que crea la conexion a la base de datos.

public class DBConnection {
    
    private static final String URL = "jdbc:mysql://localhost:3306/empresa_electrica";   //URL mySQL
    private static final String USER = "root";
    private static final String PASSWORD = "clave";

    public static Connection getConnection(){
        
        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexion Exitosa!");
        }
        catch (SQLException e) {
            System.err.println("Error al intentar conectarse a la base de datos.");
            e.printStackTrace();
        }
        return conn;
    }
}
