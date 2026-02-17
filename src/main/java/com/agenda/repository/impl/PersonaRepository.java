package com.agenda.repository.impl;

import com.agenda.model.Persona;
import com.agenda.model.Direccion;
import com.agenda.repository.IPersonaRepository;
import com.agenda.repository.IDireccionRepository;
import com.agenda.config.DatabaseConnection;
import com.agenda.mapper.PersonaMapper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaRepository implements IPersonaRepository {

    private final DatabaseConnection dbConnection;
    private final IDireccionRepository direccionRepository;
    private final PersonaMapper mapper;

    public PersonaRepository(DatabaseConnection dbConnection,
                             IDireccionRepository direccionRepository) {
        this.dbConnection = dbConnection;
        this.direccionRepository = direccionRepository;
        this.mapper = new PersonaMapper();
    }

    @Override
    public List<Persona> obtenerTodas() throws SQLException {
        List<Persona> personas = new ArrayList<>();
        String sql = "SELECT id, nombre FROM Personas ORDER BY nombre";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Persona persona = mapper.mapRow(rs);
                cargarTelefonos(conn, persona);
                persona.setDirecciones(direccionRepository.obtenerDireccionesPorPersona(persona.getId()));
                personas.add(persona);
            }
        }
        return personas;
    }

    @Override
    public Persona obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre FROM Personas WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Persona persona = mapper.mapRow(rs);
                    cargarTelefonos(conn, persona);
                    persona.setDirecciones(direccionRepository.obtenerDireccionesPorPersona(id));
                    return persona;
                }
            }
        }
        return null;
    }

    @Override
    public void insertar(Persona persona) throws SQLException {
        String sql = "INSERT INTO Personas (nombre) VALUES (?)";

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Insertar persona
                try (PreparedStatement pstmt = conn.prepareStatement(sql,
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

                // Gestionar direcciones
                for (Direccion direccion : persona.getDirecciones()) {
                    Direccion existente = direccionRepository.buscarExistente(direccion);
                    if (existente == null) {
                        direccionRepository.insertar(direccion);
                    } else {
                        direccion.setId(existente.getId());
                        if (!existente.isCompartida()) {
                            direccionRepository.marcarComoCompartida(existente.getId());
                        }
                    }
                    direccionRepository.asignarADireccion(persona.getId(), direccion.getId(),
                            direccion.getTipoUso());
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void actualizar(Persona persona) throws SQLException {
        String sql = "UPDATE Personas SET nombre = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Actualizar persona
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, persona.getNombre());
                    pstmt.setInt(2, persona.getId());
                    pstmt.executeUpdate();
                }

                // Actualizar teléfonos
                eliminarTelefonos(conn, persona.getId());
                insertarTelefonos(conn, persona);

                // Actualizar direcciones
                direccionRepository.eliminarRelacionesDePersona(persona.getId());
                for (Direccion direccion : persona.getDirecciones()) {
                    Direccion existente = direccionRepository.buscarExistente(direccion);
                    if (existente == null) {
                        direccionRepository.insertar(direccion);
                    } else {
                        direccion.setId(existente.getId());
                        if (!existente.isCompartida()) {
                            direccionRepository.marcarComoCompartida(existente.getId());
                        }
                    }
                    direccionRepository.asignarADireccion(persona.getId(), direccion.getId(),
                            direccion.getTipoUso());
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Personas WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    private void cargarTelefonos(Connection conn, Persona persona) throws SQLException {
        String sql = "SELECT telefono FROM Telefonos WHERE personaId = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, persona.getId());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    persona.agregarTelefono(rs.getString("telefono"));
                }
            }
        }
    }

    private void insertarTelefonos(Connection conn, Persona persona) throws SQLException {
        if (persona.getTelefonos().isEmpty()) return;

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

    private void eliminarTelefonos(Connection conn, int personaId) throws SQLException {
        String sql = "DELETE FROM Telefonos WHERE personaId = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            pstmt.executeUpdate();
        }
    }
}