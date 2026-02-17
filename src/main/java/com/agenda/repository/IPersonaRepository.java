package com.agenda.repository;

import com.agenda.model.Persona;
import java.sql.SQLException;
import java.util.List;

public interface IPersonaRepository {
    List<Persona> obtenerTodas() throws SQLException;
    Persona obtenerPorId(int id) throws SQLException;
    void insertar(Persona persona) throws SQLException;
    void actualizar(Persona persona) throws SQLException;
    void eliminar(int id) throws SQLException;
}