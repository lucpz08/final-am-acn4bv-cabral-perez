package com.example.tcg;

/**
 * Publicación del marketplace (pantalla Explorar).
 * Se lee de la colección "publicaciones" de Firestore (ver {@link PublicacionRepositorio}).
 */
public class Publicacion {

    public enum Intencion {
        VENDO(R.color.primary),
        CAMBIO(R.color.accent),
        BUSCO(R.color.gold);

        public final int colorRes;

        Intencion(int colorRes) {
            this.colorRes = colorRes;
        }
    }

    public final String nombreCarta;
    public final String set;
    public final String numero;
    public final String imageUrl;
    public final Intencion intencion;
    /** null cuando la publicación no tiene precio (cambio / búsqueda). */
    public final Integer precio;
    public final String vendedor;
    public final float ratingVendedor;
    public final String provincia;
    /** Orden de publicación: mayor = más reciente. */
    public final int orden;

    public Publicacion(String nombreCarta, String set, String numero, String imageUrl,
                       Intencion intencion, Integer precio, String vendedor,
                       float ratingVendedor, String provincia, int orden) {
        this.nombreCarta = nombreCarta;
        this.set = set;
        this.numero = numero;
        this.imageUrl = imageUrl;
        this.intencion = intencion;
        this.precio = precio;
        this.vendedor = vendedor;
        this.ratingVendedor = ratingVendedor;
        this.provincia = provincia;
        this.orden = orden;
    }
}
