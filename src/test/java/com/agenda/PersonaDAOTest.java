package com.agenda;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonaDAOTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private Statement mockStatement;

    @Mock
    private ResultSet mockResultSet;

    @Mock
    private ResultSet mockGeneratedKeys;

    @InjectMocks
    private PersonaDAO personaDAO;

    @Test
    void testObtenerTodas() throws Exception {
        try (MockedStatic<DatabaseConfig> mockedConfig = mockStatic(DatabaseConfig.class)) {
            mockedConfig.when(DatabaseConfig::getConnection).thenReturn(mockConnection);

            when(mockConnection.createStatement()).thenReturn(mockStatement);
            when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(true, true, false);

            when(mockResultSet.getInt("id")).thenReturn(1, 2);
            when(mockResultSet.getString("nombre")).thenReturn("Juan", "María");
            when(mockResultSet.getString("direccion")).thenReturn("Dir1", "Dir2");
            when(mockResultSet.getString("telefonos")).thenReturn("111-1111,222-2222", null);

            List<Persona> personas = personaDAO.obtenerTodas();

            assertEquals(2, personas.size());
            assertEquals("Juan", personas.get(0).getNombre());
            assertEquals(2, personas.get(0).getTelefonos().size());
            assertEquals(0, personas.get(1).getTelefonos().size());

            verify(mockConnection).createStatement();
            verify(mockStatement).executeQuery(anyString());
            verify(mockResultSet, times(3)).next();
        }
    }

    @Test
    void testInsertarPersonaConTelefonos() throws Exception {
        try (MockedStatic<DatabaseConfig> mockedConfig = mockStatic(DatabaseConfig.class)) {
            mockedConfig.when(DatabaseConfig::getConnection).thenReturn(mockConnection);

            when(mockConnection.prepareStatement(
                    eq("INSERT INTO Personas (nombre, direccion) VALUES (?, ?)"),
                    eq(Statement.RETURN_GENERATED_KEYS)
            )).thenReturn(mockPreparedStatement);

            when(mockConnection.prepareStatement(
                    eq("INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)")
            )).thenReturn(mockPreparedStatement);

            when(mockPreparedStatement.executeUpdate()).thenReturn(1);
            when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockGeneratedKeys);
            when(mockGeneratedKeys.next()).thenReturn(true);
            when(mockGeneratedKeys.getInt(1)).thenReturn(1);

            Persona persona = new Persona("Test", "Dirección");
            persona.agregarTelefono("555-1234");
            persona.agregarTelefono("555-5678");

            personaDAO.insertar(persona);

            assertEquals(1, persona.getId());

            verify(mockConnection).setAutoCommit(false);
            verify(mockConnection).commit();
            verify(mockPreparedStatement).setString(1, "Test");
            verify(mockPreparedStatement).setString(2, "Dirección");
            verify(mockPreparedStatement, times(2)).addBatch();
            verify(mockPreparedStatement).executeBatch();
        }
    }

    @Test
    void testEliminarPersona() throws Exception {
        try (MockedStatic<DatabaseConfig> mockedConfig = mockStatic(DatabaseConfig.class)) {
            mockedConfig.when(DatabaseConfig::getConnection).thenReturn(mockConnection);

            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeUpdate()).thenReturn(1);

            personaDAO.eliminar(1);

            verify(mockPreparedStatement).setInt(1, 1);
            verify(mockPreparedStatement).executeUpdate();
        }
    }
}