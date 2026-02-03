package com.agenda;

import org.junit.jupiter.api.*;
import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonaDAOIntegrationTest {

    private static PersonaDAO personaDAO;

    @BeforeAll
    static void setUp() {
        personaDAO = new PersonaDAO();
    }

    @BeforeEach
    void limpiarBaseDatos() throws SQLException {
        // Limpiar datos de prueba antes de cada test
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Telefonos");
            stmt.execute("DELETE FROM Personas");
        }
    }

    @Test
    @Order(1)
    @DisplayName("Insertar nueva persona sin teléfonos")
    void testInsertarPersonaSinTelefonos() throws SQLException {
        Persona persona = new Persona("Juan Pérez", "Calle Falsa 123");

        personaDAO.insertar(persona);

        assertTrue(persona.getId() > 0, "Debe asignarse un ID automático");

        List<Persona> personas = personaDAO.obtenerTodas();
        assertEquals(1, personas.size());
        assertEquals("Juan Pérez", personas.get(0).getNombre());
        assertEquals("Calle Falsa 123", personas.get(0).getDireccion());
        assertTrue(personas.get(0).getTelefonos().isEmpty());
    }

    @Test
    @Order(2)
    @DisplayName("Insertar persona con múltiples teléfonos")
    void testInsertarPersonaConTelefonos() throws SQLException {
        Persona persona = new Persona("María García", "Avenida Siempre Viva 742");
        persona.agregarTelefono("555-1111");
        persona.agregarTelefono("555-2222");
        persona.agregarTelefono("555-3333");

        personaDAO.insertar(persona);

        List<Persona> personas = personaDAO.obtenerTodas();
        assertEquals(1, personas.size());

        Persona recuperada = personas.get(0);
        assertEquals(3, recuperada.getTelefonos().size());
        assertTrue(recuperada.getTelefonos().contains("555-1111"));
        assertTrue(recuperada.getTelefonos().contains("555-2222"));
        assertTrue(recuperada.getTelefonos().contains("555-3333"));
    }

    @Test
    @Order(3)
    @DisplayName("Actualizar persona y sus teléfonos")
    void testActualizarPersona() throws SQLException {
        // Insertar persona inicial
        Persona persona = new Persona("Nombre Original", "Dirección Original");
        persona.agregarTelefono("111-1111");
        personaDAO.insertar(persona);

        int id = persona.getId();

        // Actualizar persona
        Persona actualizada = new Persona("Nombre Actualizado", "Dirección Actualizada");
        actualizada.setId(id);
        actualizada.agregarTelefono("999-9999");
        actualizada.agregarTelefono("888-8888");

        personaDAO.actualizar(actualizada);

        // Verificar cambios
        List<Persona> personas = personaDAO.obtenerTodas();
        assertEquals(1, personas.size());

        Persona recuperada = personas.get(0);
        assertEquals("Nombre Actualizado", recuperada.getNombre());
        assertEquals("Dirección Actualizada", recuperada.getDireccion());
        assertEquals(2, recuperada.getTelefonos().size());
        assertTrue(recuperada.getTelefonos().contains("999-9999"));
        assertTrue(recuperada.getTelefonos().contains("888-8888"));
        assertFalse(recuperada.getTelefonos().contains("111-1111"));
    }

    @Test
    @Order(4)
    @DisplayName("Eliminar persona (con cascade delete de teléfonos)")
    void testEliminarPersona() throws SQLException {
        // Insertar persona con teléfonos
        Persona persona = new Persona("Para Eliminar", "Dirección");
        persona.agregarTelefono("555-1234");
        persona.agregarTelefono("555-5678");
        personaDAO.insertar(persona);

        // Verificar que se insertó
        List<Persona> antes = personaDAO.obtenerTodas();
        assertEquals(1, antes.size());

        // Eliminar
        personaDAO.eliminar(persona.getId());

        // Verificar que se eliminó
        List<Persona> despues = personaDAO.obtenerTodas();
        assertTrue(despues.isEmpty());
    }

    @Test
    @Order(5)
    @DisplayName("Múltiples personas en la base de datos")
    void testMultiplesPersonas() throws SQLException {
        // Persona 1 con teléfonos
        Persona persona1 = new Persona("Persona 1", "Dirección 1");
        persona1.agregarTelefono("111-1111");
        personaDAO.insertar(persona1);

        // Persona 2 sin teléfonos
        Persona persona2 = new Persona("Persona 2", "Dirección 2");
        personaDAO.insertar(persona2);

        // Persona 3 con múltiples teléfonos
        Persona persona3 = new Persona("Persona 3", "Dirección 3");
        persona3.agregarTelefono("333-1111");
        persona3.agregarTelefono("333-2222");
        persona3.agregarTelefono("333-3333");
        personaDAO.insertar(persona3);

        // Verificar todas las personas
        List<Persona> personas = personaDAO.obtenerTodas();
        assertEquals(3, personas.size());

        // Verificar conteo de teléfonos
        long totalTelefonos = personas.stream()
                .mapToInt(p -> p.getTelefonos().size())
                .sum();
        assertEquals(4, totalTelefonos);
    }
}