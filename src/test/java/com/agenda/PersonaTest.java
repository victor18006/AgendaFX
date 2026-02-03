package com.agenda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class PersonaTest {

    private Persona persona;

    @BeforeEach
    void setUp() {
        persona = new Persona();
    }

    @Test
    void testConstructorVacio() {
        assertNotNull(persona.getTelefonos());
        assertTrue(persona.getTelefonos().isEmpty());
    }

    @Test
    void testConstructorConParametros() {
        Persona p = new Persona("Juan Pérez", "Calle Falsa 123");
        assertEquals("Juan Pérez", p.getNombre());
        assertEquals("Calle Falsa 123", p.getDireccion());
        assertNotNull(p.getTelefonos());
        assertTrue(p.getTelefonos().isEmpty());
    }

    @Test
    void testSettersAndGetters() {
        persona.setId(1);
        persona.setNombre("María García");
        persona.setDireccion("Avenida Siempre Viva 742");

        assertEquals(1, persona.getId());
        assertEquals("María García", persona.getNombre());
        assertEquals("Avenida Siempre Viva 742", persona.getDireccion());
    }

    @Test
    void testAgregarTelefono() {
        persona.agregarTelefono("555-1234567");
        persona.agregarTelefono("555-7654321");

        assertEquals(2, persona.getTelefonos().size());
        assertTrue(persona.getTelefonos().contains("555-1234567"));
        assertTrue(persona.getTelefonos().contains("555-7654321"));
    }

    @Test
    void testSetTelefonos() {
        persona.agregarTelefono("111-1111");

        persona.setTelefonos(Arrays.asList("222-2222", "333-3333"));

        assertEquals(2, persona.getTelefonos().size());
        assertTrue(persona.getTelefonos().contains("222-2222"));
        assertTrue(persona.getTelefonos().contains("333-3333"));
        assertFalse(persona.getTelefonos().contains("111-1111"));
    }

    @Test
    void testToString() {
        persona.setNombre("Carlos López");
        persona.setDireccion("Calle Real 456");

        String expected = "Carlos López - Calle Real 456";
        assertEquals(expected, persona.toString());
    }

    @ParameterizedTest
    @CsvSource({
            "Ana, Calle 1, 'Ana - Calle 1'",
            "Luis, Avenida 2, 'Luis - Avenida 2'",
            "'', '', ' - '"
    })
    void testToStringParametrizado(String nombre, String direccion, String expected) {
        Persona p = new Persona(nombre, direccion);
        assertEquals(expected, p.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567890", "555-1234", "+(52)-55-1234-5678"})
    void testAgregarDiferentesFormatosTelefono(String telefono) {
        persona.agregarTelefono(telefono);
        assertEquals(1, persona.getTelefonos().size());
        assertEquals(telefono, persona.getTelefonos().get(0));
    }
}