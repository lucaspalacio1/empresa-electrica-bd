package com.proyecto;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class App 
{
    public static void main( String[] args )
    {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== MENÚ PRINCIPAL ===");
        System.out.println("1. Insertar usuario");
        System.out.println("2. Eliminar reclamo");
        System.out.println("3. Listar reclamos");
        System.out.print("Seleccione una opción: ");
        int opcion = sc.nextInt();
        sc.nextLine(); // limpiar el buffer

        switch (opcion) {
            case 1:
                System.out.print("Ingrese la dirección del usuario: ");
                String direccion = sc.nextLine();

                System.out.print("Ingrese el teléfono del usuario: ");
                String telefono = sc.nextLine();

                insertarUsuario(direccion, telefono);
                break;

            case 2:
                System.out.print("Ingrese el número del reclamo a eliminar: ");
                int nroReclamo = sc.nextInt();
                eliminarReclamo(nroReclamo);
                break;

            case 3:
                System.out.print("Ingrese el número del usuario para listar reclamos: ");
                int nroUsuario = sc.nextInt();
                listarReclamos(nroUsuario);
                break;

            default:
                System.out.println("Opción inválida.");
        }

        sc.close();
    }

    public static void insertarUsuario(String direccion, String telefono){

        //Consulta SQL
        String sql = "INSERT INTO Usuario(direccion, telefono) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection(); 
            PreparedStatement ps = conn.prepareStatement(sql)) {

            //Parametros
            ps.setString(1, direccion);
            ps.setString(2, telefono);

            //Ejecucion
            int filas = ps.executeUpdate();
            System.out.println("Se insertaron " + filas + " filas(s) correctamente.");
            
        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());

        }
    }

    public static void eliminarReclamo(int reclamo){
        
        String sql = "DELETE FROM Reclamo WHERE nro_reclamo = ?";

        try (Connection conn = DBConnection.getConnection(); 
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, reclamo);

            int filas = ps.executeUpdate();
            if (filas > 0) {
                System.out.println("Reclamo eliminado.");
            } else{
                System.out.println("No se encontro el reclamo.");
            }


        } catch (SQLException e) {
            System.err.println("Error al eliminar reclamo: " + e.getMessage());
        }
    }

    public static void listarReclamos(int nroUsuario){
        
        String sql = "SELECT r.nro_reclamo, r.fecha_realizacion, COUNT(l.nro_llamado) AS cantidad_rellamados " +
                        "FROM Reclamo r " +
                        "LEFT JOIN Llamado l ON r.nro_reclamo = l.nro_reclamo " +
                        "WHERE r.nro_usuario = ? " +
                        "GROUP BY r.nro_reclamo, r.fecha_realizacion";
        

        try (Connection conn = DBConnection.getConnection(); 
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, nroUsuario);
            

            try (ResultSet rs = ps.executeQuery()) {
                //Recorro la consulta en el ResultSet
                while (rs.next()) { 
                    int nroReclamo = rs.getInt("nro_reclamo");
                    Date fecha = rs.getDate("fecha_realizacion");
                    int cantRellamados = rs.getInt("cantidad_rellamados");
                    System.out.println("Reclamo #" + nroReclamo + ", Fecha: " + fecha + ", Rellamados: " + cantRellamados);  //Imprimo los reclamos
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al listar los reclamos: " + e.getMessage());
        }
    }
    
}
