package com.example.tcg;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Lectura y escritura del perfil del usuario en Firestore.
 * Las pantallas usan esta clase en lugar de hablar directo con la base de datos.
 */
public final class UsuarioRepositorio {

    private static final String COLECCION_USUARIOS = "usuarios";

    /** Respuesta asíncrona: Firestore contesta más tarde, no en el momento. */
    public interface Callback<T> {
        void onExito(T resultado);

        void onError(Exception error);
    }

    private UsuarioRepositorio() {
    }

    private static DocumentReference documentoDe(String uid) {
        return FirebaseFirestore.getInstance()
                .collection(COLECCION_USUARIOS)
                .document(uid);
    }

    /**
     * Trae el perfil del usuario. Si todavía no tiene documento
     * (cuenta recién creada o creada antes de usar Firestore), lo crea con datos iniciales.
     */
    public static void obtenerOCrear(FirebaseUser usuario, Callback<Usuario> callback) {
        documentoDe(usuario.getUid()).get()
                .addOnSuccessListener(documento -> {
                    Usuario perfil = documento.exists() ? documento.toObject(Usuario.class) : null;
                    if (perfil != null) {
                        callback.onExito(perfil);
                    } else {
                        crear(usuario, callback);
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    private static void crear(FirebaseUser usuario, Callback<Usuario> callback) {
        String email = usuario.getEmail();
        // Nombre inicial: la parte del email antes del @, se puede cambiar desde "Editar perfil"
        String nombre = email != null && email.contains("@")
                ? email.substring(0, email.indexOf('@'))
                : email;

        Usuario nuevo = new Usuario(nombre, email, null);
        documentoDe(usuario.getUid()).set(nuevo)
                .addOnSuccessListener(sinResultado -> callback.onExito(nuevo))
                .addOnFailureListener(callback::onError);
    }

    /** Guarda los datos editables del perfil sin pisar el resto de los campos del documento. */
    public static void actualizarPerfil(String uid, String nombre, String provincia,
                                        Callback<Void> callback) {
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", nombre);
        cambios.put("provincia", provincia);

        documentoDe(uid).set(cambios, SetOptions.merge())
                .addOnSuccessListener(callback::onExito)
                .addOnFailureListener(callback::onError);
    }
}
