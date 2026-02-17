package com.agenda.repository.impl;

import com.agenda.model.Direccion;
import com.agenda.repository.IDireccionRepository;
import com.agenda.config.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DireccionRepository implements IDireccionRepository {

    private final DatabaseConnection dbConnection;

    public DireccionRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public Direccion insertar(Direccion direccion) throws SQLException {
        String sql = "INSERT INTO Direcciones (calle, numero_exterior, numero_interior, colonia, " +
                "ciudad, estado, codigo_postal, tipo, compartida) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, direccion.getCalle());
            pstmt.setString(2, direccion.getNumeroExterior());
            pstmt.setString(3, direccion.getNumeroInterior());
            pstmt.setString(4, direccion.getColonia());
            pstmt.setString(5, direccion.getCiudad());
            pstmt.setString(6, direccion.getEstado());
            pstmt.setString(7, direccion.getCodigoPostal());
            pstmt.setString(8, direccion.getTipo());
            pstmt.setBoolean(9, direccion.isCompartida());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    direccion.setId(rs.getInt(1));
                }
            }
        }
        return direccion;
    }

    @Override
    public Direccion obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Direcciones WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Direccion buscarExistente(Direccion direccion) throws SQLException {
        String sql = "SELECT * FROM Direcciones WHERE calle = ? AND numero_exterior = ? " +
                "AND colonia = ? AND codigo_postal = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, direccion.getCalle());
            pstmt.setString(2, direccion.getNumeroExterior());
            pstmt.setString(3, direccion.getColonia());
            pstmt.setString(4, direccion.getCodigoPostal());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Direccion> obtenerDireccionesCompartidas() throws SQLException {
        List<Direccion> direcciones = new ArrayList<>();
        String sql = "SELECT * FROM Direcciones WHERE compartida = true ORDER BY calle";

        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                direcciones.add(mapRow(rs));
            }
        }
        return direcciones;
    }

    @Override
    public List<Direccion> obtenerDireccionesPorPersona(int personaId) throws SQLException {
        List<Direccion> direcciones = new ArrayList<>();
        String sql = "SELECT d.*, pd.tipo_uso FROM Direcciones d " +
                "JOIN PersonaDireccion pd ON d.id = pd.direccionId " +
                "WHERE pd.personaId = ? ORDER BY d.calle";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, personaId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Direccion direccion = mapRow(rs);
                    direccion.setTipoUso(rs.getString("tipo_uso"));
                    direcciones.add(direccion);
                }
            }
        }
        return direcciones;
    }

    @Override
    public void marcarComoCompartida(int direccionId) throws SQLException {
        String sql = "UPDATE Direcciones SET compartida = true WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, direccionId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void asignarADireccion(int personaId, int direccionId, String tipoUso) throws SQLException {
        String sql = "INSERT INTO PersonaDireccion (personaId, direccionId, tipo_uso) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            pstmt.setInt(2, direccionId);
            pstmt.setString(3, tipoUso);
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminarRelacionesDePersona(int personaId) throws SQLException {
        String sql = "DELETE FROM PersonaDireccion WHERE personaId = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            pstmt.executeUpdate();
        }
    }

    private Direccion mapRow(ResultSet rs) throws SQLException {
        Direccion direccion = new Direccion();
        direccion.setId(rs.getInt("id"));
        direccion.setCalle(rs.getString("calle"));
        direccion.setNumeroExterior(rs.getString("numero_exterior"));
        direccion.setNumeroInterior(rs.getString("numero_interior"));
        direccion.setColonia(rs.getString("colonia"));
        direccion.setCiudad(rs.getString("ciudad"));
        direccion.setEstado(rs.getString("estado"));
        direccion.setCodigoPostal(rs.getString("codigo_postal"));
        direccion.setTipo(rs.getString("tipo"));
        direccion.setCompartida(rs.getBoolean("compartida"));
        return direccion;
    }
}