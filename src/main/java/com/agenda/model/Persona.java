package com.agenda.model;

import java.util.ArrayList;
import java.util.List;

public class Persona {
    private int id;
    private String nombre;
    private List<String> telefonos;
    private List<Direccion> direcciones;

    public Persona() {
        this.telefonos = new ArrayList<>();
        this.direcciones = new ArrayList<>();
    }

    public Persona(String nombre) {
        this();
        this.nombre = nombre;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public List<String> getTelefonos() { return telefonos; }
    public void setTelefonos(List<String> telefonos) { this.telefonos = telefonos; }

    public List<Direccion> getDirecciones() { return direcciones; }
    public void setDirecciones(List<Direccion> direcciones) { this.direcciones = direcciones; }

    // Métodos de negocio
    public void agregarTelefono(String telefono) {
        if (telefono != null && !telefono.trim().isEmpty()) {
            this.telefonos.add(telefono.trim());
        }
    }

    public void agregarDireccion(Direccion direccion) {
        if (direccion != null && !this.direcciones.contains(direccion)) {
            this.direcciones.add(direccion);
        }
    }

    public void eliminarDireccion(Direccion direccion) {
        this.direcciones.remove(direccion);
    }

    public Direccion obtenerDireccionPrincipal() {
        return direcciones.stream()
                .filter(d -> "PRINCIPAL".equals(d.getTipoUso()))
                .findFirst()
                .orElse(direcciones.isEmpty() ? null : direcciones.get(0));
    }
}