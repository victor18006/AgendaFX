package com.agenda;

import java.sql.*;

public class AgendaDB {
    private static final String URL = "jdbc:mariadb://localhost:3306/agenda" +
            "?useMysqlMetadata=true" +
            "&useSSL=false" +
            "&allowPublicKeyRetrieval=true";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    public static void main(String[] args) {
        System.out.println("PRUEBA DE CONEXIÓN A MARIA DB");

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            System.out.println("Conexión exitosa!");

            // Mostrar tablas
            ResultSet rs = stmt.executeQuery("SHOW TABLES");
            System.out.println("\nTablas en la base de datos:");
            while (rs.next()) {
                System.out.println("   - " + rs.getString(1));
            }
            rs.close();

            // Contar personas
            rs = stmt.executeQuery("SELECT COUNT(*) FROM Personas");
            if (rs.next()) {
                System.out.println("\n👥 Total de personas: " + rs.getInt(1));
            }
            rs.close();

            // Mostrar personas con teléfonos
            System.out.println("\nLista de personas:");
            rs = stmt.executeQuery("SELECT p.*, GROUP_CONCAT(t.telefono) as telefonos " +
                    "FROM Personas p LEFT JOIN Telefonos t ON p.id = t.personaId " +
                    "GROUP BY p.id");

            boolean hayDatos = false;
            while (rs.next()) {
                hayDatos = true;
                System.out.println("\nID: " + rs.getInt("id"));
                System.out.println("Nombre: " + rs.getString("nombre"));
                System.out.println("Dirección: " + rs.getString("direccion"));

                String telefonos = rs.getString("telefonos");
                System.out.println("Teléfonos: " + (telefonos != null ? telefonos : "(sin teléfonos)"));
            }

            if (!hayDatos) {
                System.out.println("No hay personas registradas.");
            }

            rs.close();

        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\nPRUEBA FINALIZADA");
    }
}