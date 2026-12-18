package com.example.tcg;

/**
 * Respuesta de una operación asíncrona (Firestore contesta más tarde, no en el momento).
 * La usan los repositorios para avisarle a la pantalla si salió bien o mal.
 */
public interface ResultadoCallback<T> {

    void onExito(T resultado);

    void onError(Exception error);
}
