package com.agenda.mapper;

import com.agenda.model.Persona;
import com.agenda.model.Direccion;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class PersonaMapper {

    public Persona mapRow(ResultSet rs) throws SQLException {
        Persona persona = new Persona();
        persona.setId(rs.getInt("id"));
        persona.setNombre(rs.getString("nombre"));
        return persona;
    }

    public String direccionToString(Direccion direccion) {
        return direccion != null ? direccion.toString() : "";
    }

    public String direccionesToString(List<Direccion> direcciones) {
        return direcciones.stream()
                .map(Direccion::toString)
                .collect(Collectors.joining(" | "));
    }

    public String telefonosToString(Persona persona) {
        return String.join(", ", persona.getTelefonos());
    }

    public String resumenPersona(Persona persona) {
        return String.format("%s (ID: %d) - %d teléfonos, %d direcciones",
                persona.getNombre(),
                persona.getId(),
                persona.getTelefonos().size(),
                persona.getDirecciones().size());
    }
}