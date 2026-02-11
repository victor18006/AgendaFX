package com.agenda;

public class PersonaDireccion {
    private int personaId;
    private int direccionId;
    private String tipoUso; // "PRINCIPAL", "SECUNDARIO", "TEMPORAL"

    public PersonaDireccion() {}

    public PersonaDireccion(int personaId, int direccionId, String tipoUso) {
        this.personaId = personaId;
        this.direccionId = direccionId;
        this.tipoUso = tipoUso;
    }

    // Getters y Setters
    public int getPersonaId() { return personaId; }
    public void setPersonaId(int personaId) { this.personaId = personaId; }

    public int getDireccionId() { return direccionId; }
    public void setDireccionId(int direccionId) { this.direccionId = direccionId; }

    public String getTipoUso() { return tipoUso; }
    public void setTipoUso(String tipoUso) { this.tipoUso = tipoUso; }

    @Override
    public String toString() {
        return "PersonaID: " + personaId + ", DireccionID: " + direccionId + ", Uso: " + tipoUso;
    }
}