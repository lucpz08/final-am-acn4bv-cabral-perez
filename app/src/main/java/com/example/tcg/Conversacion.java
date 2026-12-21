package com.example.tcg;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import java.io.Serializable;
import java.util.UUID;

/**
 * Conversación de la pantalla Chats. Es Serializable para poder enviarla completa
 * dentro de un Bundle a ConversationActivity.
 */
public class Conversacion implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Tipo de conversación. Los textos visibles salen de strings.xml. */
    public enum Categoria {
        INTERCAMBIO(R.string.categoria_intercambio, R.string.chats_trades),
        CLAIM(R.string.categoria_claim, R.string.chats_claims),
        VENTA(R.string.categoria_venta, R.string.chats_sales);

        /** Singular, para la etiqueta de cada fila ("Intercambio"). */
        @StringRes
        public final int etiquetaRes;
        /** Plural, para el filtro y el encabezado de la conversación ("Intercambios"). */
        @StringRes
        public final int nombreRes;

        Categoria(@StringRes int etiquetaRes, @StringRes int nombreRes) {
            this.etiquetaRes = etiquetaRes;
            this.nombreRes = nombreRes;
        }
    }

    private final String id = UUID.randomUUID().toString();
    private final String nombre;
    private String mensaje;
    private final Categoria categoria;
    private String hora;
    private int mensajesSinLeer;
    @ColorRes
    private final int colorAvatarRes;

    public Conversacion(String nombre, String mensaje,
                        Categoria categoria, String hora,
                        int mensajesSinLeer, @ColorRes int colorAvatarRes) {
        this.nombre = nombre;
        this.mensaje = mensaje;
        this.categoria = categoria;
        this.hora = hora;
        this.mensajesSinLeer = mensajesSinLeer;
        this.colorAvatarRes = colorAvatarRes;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getHora() {
        return hora;
    }

    public int getMensajesSinLeer() {
        return mensajesSinLeer;
    }

    void marcarComoLeida() {
        mensajesSinLeer = 0;
    }

    void actualizarUltimoMensaje(String texto, String hora) {
        this.mensaje = texto;
        this.hora = hora;
        marcarComoLeida();
    }

    @ColorRes
    public int getColorAvatarRes() {
        return colorAvatarRes;
    }
}
