package com.agenda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {
    private DireccionDAO direccionDAO = new DireccionDAO();

    public List<Persona> obtenerTodas() throws SQLException {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, GROUP_CONCAT(DISTINCT t.telefono) as telefonos " +
                "FROM Personas p " +
                "LEFT JOIN Telefonos t ON p.id = t.personaId " +
                "GROUP BY p.id, p.nombre";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Persona persona = new Persona();
                persona.setId(rs.getInt("id"));
                persona.setNombre(rs.getString("nombre"));

                // Cargar teléfonos
                String telefonosStr = rs.getString("telefonos");
                if (telefonosStr != null) {
                    for (String telefono : telefonosStr.split(",")) {
                        persona.agregarTelefono(telefono.trim());
                    }
                }

                // Cargar direcciones (NUEVO)
                cargarDireccionesDePersona(conn, persona);

                personas.add(persona);
            }
        }
        return personas;
    }

    public void insertar(Persona persona) throws SQLException {
        String sqlPersona = "INSERT INTO Personas (nombre) VALUES (?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Insertar persona
                try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona,
                        Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, persona.getNombre());
                    pstmt.executeUpdate();

                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            persona.setId(rs.getInt(1));
                        }
                    }
                }

                // Insertar teléfonos
                insertarTelefonos(conn, persona);

                // Gestionar direcciones (NUEVO)
                gestionarDirecciones(conn, persona);

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void actualizar(Persona persona) throws SQLException {
        String sqlPersona = "UPDATE Personas SET nombre = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Actualizar persona
                try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona)) {
                    pstmt.setString(1, persona.getNombre());
                    pstmt.setInt(2, persona.getId());
                    pstmt.executeUpdate();
                }

                // Eliminar teléfonos antiguos
                eliminarTelefonos(conn, persona.getId());

                // Insertar nuevos teléfonos
                insertarTelefonos(conn, persona);

                // Gestionar direcciones (NUEVO)
                gestionarDirecciones(conn, persona);

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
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

    // MÉTODOS PRIVADOS MODIFICADOS/AGREGADOS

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

    // NUEVOS MÉTODOS PARA DIRECCIONES

    private void gestionarDirecciones(Connection conn, Persona persona) throws SQLException {
        // Primero eliminar todas las relaciones existentes
        eliminarRelacionesDirecciones(conn, persona.getId());

        // Luego agregar las nuevas relaciones
        for (Direccion direccion : persona.getDirecciones()) {
            // Verificar si la dirección ya existe
            Direccion existente = direccionDAO.buscarExistente(direccion);

            if (existente == null) {
                // Insertar nueva dirección
                direccionDAO.insertar(direccion);
            } else {
                // Usar dirección existente
                direccion.setId(existente.getId());

                // Marcar como compartida si más de una persona la usará
                if (!existente.isCompartida()) {
                    // Verificar cuántas personas ya tienen esta dirección
                    if (contarPersonasConDireccion(conn, existente.getId()) > 0) {
                        direccionDAO.marcarComoCompartida(existente.getId());
                    }
                }
            }

            // Crear relación persona-dirección
            crearRelacionPersonaDireccion(conn, persona.getId(), direccion.getId(), direccion.getTipo());
        }
    }

    private void cargarDireccionesDePersona(Connection conn, Persona persona) throws SQLException {
        String sql = "SELECT d.* FROM Direcciones d " +
                "JOIN PersonaDireccion pd ON d.id = pd.direccionId " +
                "WHERE pd.personaId = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, persona.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Direccion direccion = new Direccion();
                    direccion.setId(rs.getInt("id"));
                    direccion.setCalle(rs.getString("calle"));
                    direccion.setNumeroExterior(rs.getString("numero_exterior"));
                    direccion.setNumeroInterior(rs.getString("numero_interior"));
                    direccion.setColonia(rs.getString("colonia"));
                    direccion.setMunicipio(rs.getString("municipio"));
                    direccion.setEstado(rs.getString("estado"));
                    direccion.setCodigoPostal(rs.getString("codigo_postal"));
                    direccion.setTipo(rs.getString("tipo"));
                    direccion.setCompartida(rs.getBoolean("compartida"));

                    persona.agregarDireccion(direccion);
                }
            }
        }
    }

    private void eliminarRelacionesDirecciones(Connection conn, int personaId) throws SQLException {
        String sql = "DELETE FROM PersonaDireccion WHERE personaId = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            pstmt.executeUpdate();
        }
    }

    private int contarPersonasConDireccion(Connection conn, int direccionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM PersonaDireccion WHERE direccionId = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, direccionId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private void crearRelacionPersonaDireccion(Connection conn, int personaId, int direccionId, String tipoUso) throws SQLException {
        String sql = "INSERT INTO PersonaDireccion (personaId, direccionId, tipo_uso) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            pstmt.setInt(2, direccionId);
            pstmt.setString(3, tipoUso);
            pstmt.executeUpdate();
        }
    }
}