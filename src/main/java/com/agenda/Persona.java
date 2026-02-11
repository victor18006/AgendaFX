package com.agenda;

import java.util.ArrayList;
import java.util.List;

public class Persona {
    private int id;
    private String nombre;
    private List<String> telefonos;
    private List<Direccion> direcciones; // CAMBIO: De String a List<Direccion>

    public Persona() {
        telefonos = new ArrayList<>();
        direcciones = new ArrayList<>(); // Inicializar lista de direcciones
    }

    public Persona(String nombre, String direccion) {
        this();
        this.nombre = nombre;
        // Nota: El parámetro 'direccion' ya no se usa directamente
        // Se mantiene por compatibilidad con código existente
    }

    // Nuevo constructor para compatibilidad
    public Persona(String nombre) {
        this();
        this.nombre = nombre;
    }

    // Getters y Setters existentes
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    // Método modificado para compatibilidad
    public String getDireccion() {
        if (!direcciones.isEmpty()) {
            return direcciones.get(0).toString(); // Retorna primera dirección como String
        }
        return "";
    }

    // Nuevo setter para compatibilidad
    public void setDireccion(String direccionStr) {
        // Para compatibilidad con código existente
        if (!direccionStr.isEmpty()) {
            Direccion dir = new Direccion();
            // Parsear el string de dirección si es necesario
            // Implementación simplificada
            direcciones.clear();
            direcciones.add(dir);
        }
    }

    public List<String> getTelefonos() { return telefonos; }
    public void setTelefonos(List<String> telefonos) { this.telefonos = telefonos; }

    public void agregarTelefono(String telefono) {
        telefonos.add(telefono);
    }

    // NUEVOS MÉTODOS PARA GESTIONAR DIRECCIONES
    public List<Direccion> getDirecciones() { return direcciones; }
    public void setDirecciones(List<Direccion> direcciones) { this.direcciones = direcciones; }

    public void agregarDireccion(Direccion direccion) {
        if (!direcciones.contains(direccion)) {
            direcciones.add(direccion);
        }
    }

    public void eliminarDireccion(Direccion direccion) {
        direcciones.remove(direccion);
    }

    public Direccion obtenerDireccionPrincipal() {
        for (Direccion dir : direcciones) {
            if ("CASA".equals(dir.getTipo())) {
                return dir;
            }
        }
        return direcciones.isEmpty() ? null : direcciones.get(0);
    }

    @Override
    public String toString() {
        return nombre + " - " + getDireccion(); // Usa getDireccion() para compatibilidad
    }
}