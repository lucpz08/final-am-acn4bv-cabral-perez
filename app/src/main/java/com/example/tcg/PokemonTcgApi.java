package com.example.tcg;

import android.content.Context;
import android.net.Uri;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Cliente de la Pokémon TCG API (https://pokemontcg.io) hecho con la biblioteca Volley.
 * Volley maneja el hilo de red y entrega la respuesta en el hilo principal,
 * así que los callbacks pueden actualizar la interfaz directamente.
 */
public class PokemonTcgApi {

    private static final String CARDS_URL = "https://api.pokemontcg.io/v2/cards";
    private static final int CANTIDAD_RESULTADOS_BUSQUEDA = 20;
    private static final int TIMEOUT_MS = 10000;
    private static final int REINTENTOS = 1;

    private final RequestQueue colaDeSolicitudes;

    public interface CardsCallback {
        void onSuccess(List<Card> cards);

        void onError(Exception e);
    }

    public PokemonTcgApi(Context context) {
        // Se usa el contexto de la aplicación para no retener la Activity
        colaDeSolicitudes = Volley.newRequestQueue(context.getApplicationContext());
    }

    /** Busca cartas cuyo nombre empiece con el texto ingresado (ej: "char" → Charizard, Charmander…). */
    public void searchCards(String query, CardsCallback callback) {
        String url = Uri.parse(CARDS_URL).buildUpon()
                .appendQueryParameter("q", "name:" + query.trim() + "*")
                .appendQueryParameter("pageSize", String.valueOf(CANTIDAD_RESULTADOS_BUSQUEDA))
                .build()
                .toString();

        JsonObjectRequest solicitud = new JsonObjectRequest(
                url,
                respuesta -> {
                    try {
                        callback.onSuccess(parsearCartas(respuesta));
                    } catch (JSONException e) {
                        callback.onError(e);
                    }
                },
                callback::onError
        );

        solicitud.setRetryPolicy(new DefaultRetryPolicy(
                TIMEOUT_MS, REINTENTOS, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        solicitud.setTag(this);

        colaDeSolicitudes.add(solicitud);
    }

    /** Cancela las búsquedas en curso (por ejemplo, al cerrar la pantalla). */
    public void cancelarSolicitudes() {
        colaDeSolicitudes.cancelAll(this);
    }

    private List<Card> parsearCartas(JSONObject respuesta) throws JSONException {
        JSONArray data = respuesta.getJSONArray("data");
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < data.length(); i++) {
            JSONObject cardJson = data.getJSONObject(i);
            String name = cardJson.getString("name");
            String imageUrl = cardJson.getJSONObject("images").getString("small");
            cards.add(new Card(name, imageUrl));
        }
        return cards;
    }
}
