package com.example.tcg;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Publicaciones del marketplace (pantalla Explorar), guardadas en la colección
 * "publicaciones" de Firestore. La app solo las lee; se cargan con firestore/seed_publicaciones.sh
 */
public final class PublicacionRepositorio {

    private static final String TAG = "PublicacionRepositorio";
    private static final String COLECCION_PUBLICACIONES = "publicaciones";

    private PublicacionRepositorio() {
    }

    public static void obtenerPublicaciones(ResultadoCallback<List<Publicacion>> callback) {
        FirebaseFirestore.getInstance()
                .collection(COLECCION_PUBLICACIONES)
                .get()
                .addOnSuccessListener(resultado -> {
                    List<Publicacion> publicaciones = new ArrayList<>();
                    for (DocumentSnapshot documento : resultado.getDocuments()) {
                        Publicacion publicacion = desdeDocumento(documento);
                        if (publicacion != null) {
                            publicaciones.add(publicacion);
                        }
                    }
                    callback.onExito(publicaciones);
                })
                .addOnFailureListener(callback::onError);
    }

    /** Convierte un documento de Firestore en Publicacion; devuelve null si le faltan datos. */
    private static Publicacion desdeDocumento(DocumentSnapshot documento) {
        String nombreCarta = documento.getString("nombreCarta");
        String textoIntencion = documento.getString("intencion");
        if (nombreCarta == null || textoIntencion == null) {
            Log.w(TAG, "Publicación incompleta, se ignora: " + documento.getId());
            return null;
        }

        Publicacion.Intencion intencion;
        try {
            intencion = Publicacion.Intencion.valueOf(textoIntencion);
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Intención desconocida en " + documento.getId() + ": " + textoIntencion);
            return null;
        }

        // Firestore guarda los números como Long y Double
        Long precio = documento.getLong("precio");
        Double rating = documento.getDouble("ratingVendedor");
        Long orden = documento.getLong("orden");

        return new Publicacion(
                nombreCarta,
                documento.getString("set"),
                documento.getString("numero"),
                documento.getString("imageUrl"),
                intencion,
                precio != null ? precio.intValue() : null,
                documento.getString("vendedor"),
                rating != null ? rating.floatValue() : 0f,
                documento.getString("provincia"),
                orden != null ? orden.intValue() : 0
        );
    }
}
