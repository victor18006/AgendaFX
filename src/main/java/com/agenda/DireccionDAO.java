package com.agenda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DireccionDAO {

    public Direccion insertar(Direccion direccion) throws SQLException {
        String sql = "INSERT INTO Direcciones (calle, numero_exterior, numero_interior, colonia, " +
                "municipio, estado, codigo_postal, tipo, compartida) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, direccion.getCalle());
            pstmt.setString(2, direccion.getNumeroExterior());
            pstmt.setString(3, direccion.getNumeroInterior());
            pstmt.setString(4, direccion.getColonia());
            pstmt.setString(5, direccion.getMunicipio());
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

    public Direccion obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Direcciones WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapearDireccion(rs);
                }
            }
        }
        return null;
    }

    public Direccion buscarExistente(Direccion direccion) throws SQLException {
        String sql = "SELECT * FROM Direcciones WHERE calle = ? AND numero_exterior = ? " +
                "AND colonia = ? AND codigo_postal = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, direccion.getCalle());
            pstmt.setString(2, direccion.getNumeroExterior());
            pstmt.setString(3, direccion.getColonia());
            pstmt.setString(4, direccion.getCodigoPostal());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapearDireccion(rs);
                }
            }
        }
        return null;
    }

    public List<Direccion> obtenerDireccionesCompartidas() throws SQLException {
        String sql = "SELECT * FROM Direcciones WHERE compartida = true";
        List<Direccion> direcciones = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                direcciones.add(mapearDireccion(rs));
            }
        }
        return direcciones;
    }

    public void marcarComoCompartida(int direccionId) throws SQLException {
        String sql = "UPDATE Direcciones SET compartida = true WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, direccionId);
            pstmt.executeUpdate();
        }
    }

    public List<Direccion> obtenerDireccionesPorPersona(int personaId) throws SQLException {
        String sql = "SELECT d.* FROM Direcciones d " +
                "JOIN PersonaDireccion pd ON d.id = pd.direccionId " +
                "WHERE pd.personaId = ?";
        List<Direccion> direcciones = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, personaId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    direcciones.add(mapearDireccion(rs));
                }
            }
        }
        return direcciones;
    }

    private Direccion mapearDireccion(ResultSet rs) throws SQLException {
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

        return direccion;
    }
}