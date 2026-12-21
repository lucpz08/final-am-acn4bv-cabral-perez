package com.example.tcg;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Conversaciones de demostración en memoria, compartidas entre Activities.
 *  Se utiliza desde el hilo principal y se limpia al cambiar o cerrar sesión.
 */
public final class ChatRepositorio {

    private static final List<Conversacion> conversaciones = new ArrayList<>();
    private static final Map<String, List<MensajeChat>> historiales = new HashMap<>();
    private static boolean inicializado;

    private ChatRepositorio() {
    }

    public static void inicializar(String saludo, String respuesta) {
        if (inicializado) {
            return;
        }

        cargarConversaciones();
        for (Conversacion conversacion : conversaciones) {
            List<MensajeChat> mensajes = new ArrayList<>();
            mensajes.add(new MensajeChat(saludo, false));
            mensajes.add(new MensajeChat(respuesta, true));
            mensajes.add(new MensajeChat(conversacion.getMensaje(), false));
            historiales.put(conversacion.getId(), mensajes);
        }
        inicializado = true;
    }

    public static List<Conversacion> obtenerConversaciones() {
        return new ArrayList<>(conversaciones);
    }

    public static Conversacion buscar(String id) {
        for (Conversacion conversacion : conversaciones) {
            if (conversacion.getId().equals(id)) {
                return conversacion;
            }
        }
        return null;
    }

    public static List<MensajeChat> obtenerMensajes(String id) {
        List<MensajeChat> mensajes = historiales.get(id);
        return mensajes == null ? Collections.emptyList() : new ArrayList<>(mensajes);
    }

    public static boolean agregarMensaje(String id, String texto, String hora) {
        Conversacion conversacion = buscar(id);
        List<MensajeChat> mensajes = historiales.get(id);
        if (conversacion == null || mensajes == null || texto == null || texto.trim().isEmpty()) {
            return false;
        }
        String limpio = texto.trim();
        mensajes.add(new MensajeChat(limpio, true));
        conversacion.actualizarUltimoMensaje(limpio, hora);

        // La conversación más activa aparece primero en el listado.
        conversaciones.remove(conversacion);
        conversaciones.add(0, conversacion);
        return true;
    }

    public static void marcarComoLeida(String id) {
        Conversacion conversacion = buscar(id);
        if (conversacion != null) {
            conversacion.marcarComoLeida();
        }
    }

    public static Conversacion crearConversacion(String nombre, Conversacion.Categoria categoria,
                                                 String vistaPrevia) {
        String limpio = nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
        if (!inicializado || limpio.isEmpty() || categoria == null) {
            return null;
        }

        // Una nueva conversación local empieza sin historial.
        Conversacion nueva = new Conversacion(limpio, vistaPrevia, categoria, "", 0,
                R.color.avatar_violeta);
        conversaciones.add(0, nueva);
        historiales.put(nueva.getId(), new ArrayList<>());
        return nueva;
    }

    public static void reiniciar() {
        conversaciones.clear();
        historiales.clear();
        inicializado = false;
    }

    private static void cargarConversaciones() {

        // Datos de ejemplo: representan lo que llegaría del servidor de mensajería
        conversaciones.add(new Conversacion(
                "Martina Gómez",
                "¿Te sirve la Charizard por mi Umbreon?",
                Conversacion.Categoria.INTERCAMBIO,
                "15:42",
                2,
                R.color.avatar_naranja
        ));

        conversaciones.add(new Conversacion(
                "Juanpi_TCG",
                "Dale, te la guardo hasta el sábado",
                Conversacion.Categoria.CLAIM,
                "14:10",
                1,
                R.color.avatar_azul
        ));

        conversaciones.add(new Conversacion(
                "Sofía Rivas",
                "Perfecto, te paso el alias para transferir",
                Conversacion.Categoria.VENTA,
                "Ayer",
                0,
                R.color.avatar_rosa
        ));

        conversaciones.add(new Conversacion(
                "Nico Ferreyra",
                "¿Nos vemos en el local de Palermo?",
                Conversacion.Categoria.INTERCAMBIO,
                "Ayer",
                0,
                R.color.avatar_marron
        ));

        conversaciones.add(new Conversacion(
                "Lucía Paz",
                "Buenísimo, ya la marqué como reclamada",
                Conversacion.Categoria.CLAIM,
                "Lun",
                0,
                R.color.avatar_violeta
        ));
    }

}
