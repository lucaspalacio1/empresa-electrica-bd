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
        int opcion;

        do {
            System.out.println("\n=== MENÚ PRINCIPAL ===");
            System.out.println("1. Registrar usuario (persona o empresa)");
            System.out.println("2. Eliminar reclamo");
            System.out.println("3. Listar reclamos por usuario");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    registrarUsuario(sc);
                    break;
                case 2:
                    System.out.print("Ingrese el número de reclamo a eliminar: ");
                    int nroReclamo = sc.nextInt();
                    eliminarReclamo(nroReclamo);
                    break;
                case 3:
                    System.out.print("Ingrese el número de usuario: ");
                    int nroUsuario = sc.nextInt();
                    listarReclamos(nroUsuario);
                    break;
                case 4:
                    System.out.println("Saliendo del programa...");
                    break;
                default:
                    System.out.println("Opción inválida.");
            }

        } while (opcion != 4);

        sc.close();
    }

    public static void registrarUsuario(Scanner sc) {
        System.out.println("\n--- Registrar Usuario ---");
        System.out.print("Dirección: ");
        String direccion = sc.nextLine();
        System.out.print("Teléfono: ");
        String telefono = sc.nextLine();

        int nroUsuario = insertarUsuario(direccion, telefono);
        if (nroUsuario == -1) return;

        System.out.println("¿Qué tipo de usuario desea registrar?");
        System.out.println("1. Persona");
        System.out.println("2. Empresa");
        int tipo = sc.nextInt();
        sc.nextLine(); 

        if (tipo == 1) {
            System.out.print("DNI: ");
            int dni = sc.nextInt();
            sc.nextLine();
            insertarPersona(nroUsuario, dni);

        } else if (tipo == 2) {
            System.out.print("CUIT: ");
            String cuit = sc.nextLine();
            System.out.print("Capacidad instalada: ");
            int capacidad = sc.nextInt();
            insertarEmpresa(nroUsuario, cuit, capacidad);
        } else {
            System.out.println("Tipo inválido.");
        }
    }


    public static int insertarUsuario(String direccion, String telefono) {
        String sql = "INSERT INTO Usuario (direccion, telefono) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, direccion);
            ps.setString(2, telefono);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    System.out.println("Usuario registrado con ID: " + idGenerado);
                    return idGenerado;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());
        }
        return -1;
    }

    public static void insertarPersona(int nroUsuario, int dni) {
        String sql = "INSERT INTO Persona (nro_usuario, dni) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nroUsuario);
            ps.setInt(2, dni);
            ps.executeUpdate();

            System.out.println("Persona registrada correctamente.");

        } catch (SQLException e) {
            System.err.println("Error al insertar persona: " + e.getMessage());
        }
    }

    public static void insertarEmpresa(int nroUsuario, String cuit, int capacidad) {
        String sql = "INSERT INTO Empresa (nro_usuario, cuit, capacidad_instalada) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nroUsuario);
            ps.setString(2, cuit);
            ps.setInt(3, capacidad);
            ps.executeUpdate();

            System.out.println("Empresa registrada correctamente.");

        } catch (SQLException e) {
            System.err.println("Error al insertar empresa: " + e.getMessage());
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
