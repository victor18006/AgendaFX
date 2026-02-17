package com.agenda.service;

import com.agenda.model.Persona;
import com.agenda.model.Direccion;
import com.agenda.repository.IPersonaRepository;
import com.agenda.repository.IDireccionRepository;
import java.sql.SQLException;
import java.util.List;

public class PersonaService {

    private final IPersonaRepository personaRepository;
    private final IDireccionRepository direccionRepository;

    public PersonaService(IPersonaRepository personaRepository,
                          IDireccionRepository direccionRepository) {
        this.personaRepository = personaRepository;
        this.direccionRepository = direccionRepository;
    }

    public List<Persona> obtenerTodasLasPersonas() throws SQLException {
        return personaRepository.obtenerTodas();
    }

    public Persona obtenerPersonaPorId(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        return personaRepository.obtenerPorId(id);
    }

    public void guardarPersona(Persona persona) throws SQLException {
        validarPersona(persona);

        if (persona.getId() > 0) {
            personaRepository.actualizar(persona);
        } else {
            personaRepository.insertar(persona);
        }
    }

    public void eliminarPersona(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido");
        }
        personaRepository.eliminar(id);
    }

    public List<Direccion> obtenerDireccionesCompartidas() throws SQLException {
        return direccionRepository.obtenerDireccionesCompartidas();
    }

    private void validarPersona(Persona persona) {
        if (persona == null) {
            throw new IllegalArgumentException("La persona no puede ser nula");
        }
        if (persona.getNombre() == null || persona.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        // Validar que tenga al menos una dirección principal
        boolean tienePrincipal = persona.getDirecciones().stream()
                .anyMatch(d -> "PRINCIPAL".equals(d.getTipoUso()));

        if (!persona.getDirecciones().isEmpty() && !tienePrincipal) {
            // Si hay direcciones pero ninguna es principal, establecer la primera como principal
            persona.getDirecciones().get(0).setTipoUso("PRINCIPAL");
        }
    }
}