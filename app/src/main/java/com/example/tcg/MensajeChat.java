package com.example.tcg;

/** Mensaje local de demostración. No representa un envío a otro usuario. */
public final class MensajeChat {

    private final String texto;
    private final boolean propio;

    public MensajeChat(String texto, boolean propio) {
        this.texto = texto;
        this.propio = propio;
    }

    public String getTexto() {
        return texto;
    }

    public boolean esPropio() {
        return propio;
    }
}
