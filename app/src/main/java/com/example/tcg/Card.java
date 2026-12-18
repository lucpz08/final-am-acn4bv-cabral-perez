package com.example.tcg;

public class Card {

    /** Id del documento en Firestore; es null si la carta viene de la API y todavía no se guardó. */
    public final String id;
    public final String name;
    public final String imageUrl;

    public Card(String name, String imageUrl) {
        this(null, name, imageUrl);
    }

    public Card(String id, String name, String imageUrl) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
    }
}
