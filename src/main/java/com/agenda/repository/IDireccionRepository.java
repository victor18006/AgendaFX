package com.agenda.repository;

import com.agenda.model.Direccion;
import java.sql.SQLException;
import java.util.List;

public interface IDireccionRepository {
    Direccion insertar(Direccion direccion) throws SQLException;
    Direccion obtenerPorId(int id) throws SQLException;
    Direccion buscarExistente(Direccion direccion) throws SQLException;
    List<Direccion> obtenerDireccionesCompartidas() throws SQLException;
    List<Direccion> obtenerDireccionesPorPersona(int personaId) throws SQLException;
    void marcarComoCompartida(int direccionId) throws SQLException;
    void asignarADireccion(int personaId, int direccionId, String tipoUso) throws SQLException;
    void eliminarRelacionesDePersona(int personaId) throws SQLException;
}