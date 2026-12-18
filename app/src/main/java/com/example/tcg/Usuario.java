package com.example.tcg;

/**
 * Perfil del usuario tal como se guarda en Firestore:
 * colección "usuarios", un documento por cada uid de Firebase Auth.
 */
public class Usuario {

    private String nombre;
    private String email;
    private String provincia;

    // Firestore necesita un constructor vacío para convertir el documento en objeto
    public Usuario() {
    }

    public Usuario(String nombre, String email, String provincia) {
        this.nombre = nombre;
        this.email = email;
        this.provincia = provincia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }
}
