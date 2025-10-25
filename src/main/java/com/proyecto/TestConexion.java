package com.proyecto;

import java.sql.Connection;

public class TestConexion {
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();

        if (conn != null) {
            System.out.println("✅ La conexión a la base de datos funciona correctamente.");
        } else {
            System.out.println("❌ No se pudo establecer la conexión.");
        }
    }
}
