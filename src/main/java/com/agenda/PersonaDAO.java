package com.agenda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    public List<Persona> obtenerTodas() throws SQLException {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, p.direccion, GROUP_CONCAT(t.telefono) as telefonos " +
                "FROM Personas p LEFT JOIN Telefonos t ON p.id = t.personaId " +
                "GROUP BY p.id, p.nombre, p.direccion";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Persona persona = new Persona();
                persona.setId(rs.getInt("id"));
                persona.setNombre(rs.getString("nombre"));
                persona.setDireccion(rs.getString("direccion"));

                String telefonosStr = rs.getString("telefonos");
                if (telefonosStr != null) {
                    for (String telefono : telefonosStr.split(",")) {
                        persona.agregarTelefono(telefono.trim());
                    }
                }
                personas.add(persona);
            }
        }
        return personas;
    }

    public void insertar(Persona persona) throws SQLException {
        String sqlPersona = "INSERT INTO Personas (nombre, direccion) VALUES (?, ?)";
        String sqlTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            // Insertar persona
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona,
                    Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, persona.getNombre());
                pstmt.setString(2, persona.getDireccion());
                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        persona.setId(rs.getInt(1));
                    }
                }
            }

            // Insertar teléfonos
            insertarTelefonos(conn, persona);

            conn.commit();
        }
    }

    public void actualizar(Persona persona) throws SQLException {
        String sqlPersona = "UPDATE Personas SET nombre = ?, direccion = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            // Actualizar persona
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona)) {
                pstmt.setString(1, persona.getNombre());
                pstmt.setString(2, persona.getDireccion());
                pstmt.setInt(3, persona.getId());
                pstmt.executeUpdate();
            }

            // Eliminar teléfonos antiguos
            eliminarTelefonos(conn, persona.getId());

            // Insertar nuevos teléfonos
            insertarTelefonos(conn, persona);

            conn.commit();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Personas WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    private void insertarTelefonos(Connection conn, Persona persona) throws SQLException {
        if (persona.getId() > 0 && !persona.getTelefonos().isEmpty()) {
            String sql = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (String telefono : persona.getTelefonos()) {
                    pstmt.setInt(1, persona.getId());
                    pstmt.setString(2, telefono);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
        }
    }

    private void eliminarTelefonos(Connection conn, int personaId) throws SQLException {
        String sql = "DELETE FROM Telefonos WHERE personaId = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            pstmt.executeUpdate();
        }
    }
}