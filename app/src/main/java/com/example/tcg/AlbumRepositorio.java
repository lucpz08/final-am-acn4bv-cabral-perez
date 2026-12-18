package com.example.tcg;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cartas del álbum de cada usuario, guardadas en Firestore como subcolección:
 * usuarios/{uid}/cartas/{idCarta}
 */
public final class AlbumRepositorio {

    private static final String COLECCION_USUARIOS = "usuarios";
    private static final String COLECCION_CARTAS = "cartas";

    private static final String CAMPO_NOMBRE = "nombre";
    private static final String CAMPO_IMAGEN_URL = "imagenUrl";
    private static final String CAMPO_FECHA_AGREGADA = "fechaAgregada";

    private AlbumRepositorio() {
    }

    private static CollectionReference cartasDe(String uid) {
        return FirebaseFirestore.getInstance()
                .collection(COLECCION_USUARIOS)
                .document(uid)
                .collection(COLECCION_CARTAS);
    }

    /** Trae todas las cartas del álbum, en el orden en que se fueron agregando. */
    public static void obtenerCartas(String uid, ResultadoCallback<List<Card>> callback) {
        cartasDe(uid)
                .orderBy(CAMPO_FECHA_AGREGADA, Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(resultado -> {
                    List<Card> cartas = new ArrayList<>();
                    for (DocumentSnapshot documento : resultado.getDocuments()) {
                        cartas.add(new Card(
                                documento.getId(),
                                documento.getString(CAMPO_NOMBRE),
                                documento.getString(CAMPO_IMAGEN_URL)
                        ));
                    }
                    callback.onExito(cartas);
                })
                .addOnFailureListener(callback::onError);
    }

    /** Guarda la carta y devuelve una copia con el id que le asignó Firestore. */
    public static void agregarCarta(String uid, Card carta, ResultadoCallback<Card> callback) {
        Map<String, Object> datos = new HashMap<>();
        datos.put(CAMPO_NOMBRE, carta.name);
        datos.put(CAMPO_IMAGEN_URL, carta.imageUrl);
        datos.put(CAMPO_FECHA_AGREGADA, FieldValue.serverTimestamp());

        cartasDe(uid).add(datos)
                .addOnSuccessListener(documento ->
                        callback.onExito(new Card(documento.getId(), carta.name, carta.imageUrl)))
                .addOnFailureListener(callback::onError);
    }

    public static void quitarCarta(String uid, String idCarta, ResultadoCallback<Void> callback) {
        cartasDe(uid).document(idCarta).delete()
                .addOnSuccessListener(callback::onExito)
                .addOnFailureListener(callback::onError);
    }
}
