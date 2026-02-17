package com.agenda.model;

import java.util.Objects;

public class Direccion {
    private int id;
    private String calle;
    private String numeroExterior;
    private String numeroInterior;
    private String colonia;
    private String ciudad;
    private String estado;
    private String codigoPostal;
    private String tipo; // "CASA", "TRABAJO", "OTRO"
    private String tipoUso; // "PRINCIPAL", "SECUNDARIO"
    private boolean compartida;

    public Direccion() {
        this.compartida = false;
    }

    public Direccion(String calle, String numeroExterior, String colonia,
                     String ciudad, String estado, String codigoPostal, String tipo) {
        this();
        this.calle = calle;
        this.numeroExterior = numeroExterior;
        this.colonia = colonia;
        this.ciudad = ciudad;
        this.estado = estado;
        this.codigoPostal = codigoPostal;
        this.tipo = tipo;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }

    public String getNumeroExterior() { return numeroExterior; }
    public void setNumeroExterior(String numeroExterior) { this.numeroExterior = numeroExterior; }

    public String getNumeroInterior() { return numeroInterior; }
    public void setNumeroInterior(String numeroInterior) { this.numeroInterior = numeroInterior; }

    public String getColonia() { return colonia; }
    public void setColonia(String colonia) { this.colonia = colonia; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String codigoPostal) { this.codigoPostal = codigoPostal; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getTipoUso() { return tipoUso; }
    public void setTipoUso(String tipoUso) { this.tipoUso = tipoUso; }

    public boolean isCompartida() { return compartida; }
    public void setCompartida(boolean compartida) { this.compartida = compartida; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Direccion otra = (Direccion) obj;
        return Objects.equals(calle, otra.calle) &&
                Objects.equals(numeroExterior, otra.numeroExterior) &&
                Objects.equals(colonia, otra.colonia) &&
                Objects.equals(codigoPostal, otra.codigoPostal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(calle, numeroExterior, colonia, codigoPostal);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(calle).append(" #").append(numeroExterior);
        if (numeroInterior != null && !numeroInterior.isEmpty()) {
            sb.append(" Int. ").append(numeroInterior);
        }
        sb.append(", ").append(colonia)
                .append(", ").append(ciudad)
                .append(", ").append(estado)
                .append(" C.P. ").append(codigoPostal)
                .append(" [").append(tipo).append("]");
        if (compartida) {
            sb.append(" (COMPARTIDA)");
        }
        return sb.toString();
    }
}