package com.example.tcg;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseUserMetadata;

import java.util.Calendar;

/**
 * Datos del usuario logueado, compartidos entre pantallas mientras la app está abierta.
 * La autenticación la hace Firebase Auth; nombre y provincia se leen del perfil guardado
 * en Firestore (ver {@link UsuarioRepositorio}) y quedan acá para no consultarlos en cada pantalla.
 */
public final class Sesion {

    private static String uid;
    private static String email;
    private static String nombre;
    private static String provincia;
    private static int anioAlta;
    private static int cantidadCartas;
    private static int cantidadResenas;
    private static float rating;

    private Sesion() {
    }

    /**
     * @param perfil datos traídos de Firestore; puede ser null si no se pudieron cargar
     *               (por ejemplo, sin conexión), en ese caso se usan valores por defecto.
     */
    public static void iniciar(FirebaseUser usuario, Usuario perfil) {
        ChatRepositorio.reiniciar();
        uid = usuario.getUid();
        email = usuario.getEmail();
        nombre = perfil != null && perfil.getNombre() != null && !perfil.getNombre().isEmpty()
                ? perfil.getNombre()
                : getUsername();
        provincia = perfil != null ? perfil.getProvincia() : null;

        // "Miembro desde": año en que se creó la cuenta en Firebase
        Calendar calendario = Calendar.getInstance();
        FirebaseUserMetadata metadata = usuario.getMetadata();
        if (metadata != null) {
            calendario.setTimeInMillis(metadata.getCreationTimestamp());
        }
        anioAlta = calendario.get(Calendar.YEAR);
        cantidadCartas = 0;
        cantidadResenas = 0;
        rating = 0f;
    }

    public static void cerrar() {
        FirebaseAuth.getInstance().signOut();
        ChatRepositorio.reiniciar();
        uid = null;
        email = null;
        nombre = null;
        provincia = null;
    }

    public static String getUid() {
        return uid;
    }

    public static String getUsername() {
        if (email == null) return "";
        int arroba = email.indexOf('@');
        return arroba > 0 ? email.substring(0, arroba) : email;
    }

    public static String getNombre() {
        return nombre;
    }

    public static void setNombre(String nuevoNombre) {
        nombre = nuevoNombre;
    }

    public static String getProvincia() {
        return provincia;
    }

    public static void setProvincia(String nuevaProvincia) {
        provincia = nuevaProvincia;
    }

    public static int getAnioAlta() {
        return anioAlta;
    }

    public static int getCantidadCartas() {
        return cantidadCartas;
    }

    public static void setCantidadCartas(int cantidad) {
        cantidadCartas = cantidad;
    }

    public static int getCantidadResenas() {
        return cantidadResenas;
    }

    public static float getRating() {
        return rating;
    }
}
