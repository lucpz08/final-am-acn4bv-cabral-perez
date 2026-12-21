package com.example.tcg;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChatRepositorioTest {

    @Before
    public void preparar() {
        ChatRepositorio.reiniciar();
        ChatRepositorio.inicializar("Hola", "Todo bien");
    }

    @After
    public void limpiar() {
        ChatRepositorio.reiniciar();
    }

    @Test
    public void mensajesSeConservanAlVolverAlChat() {
        Conversacion chat = ChatRepositorio.obtenerConversaciones().get(0);
        assertEquals(3, ChatRepositorio.obtenerMensajes(chat.getId()).size());

        assertTrue(ChatRepositorio.agregarMensaje(chat.getId(), "Mensaje nuevo", "18:30"));
        ChatRepositorio.inicializar("Hola", "Todo bien");

        assertEquals(5, ChatRepositorio.obtenerConversaciones().size());
        assertEquals(4, ChatRepositorio.obtenerMensajes(chat.getId()).size());
        assertEquals("Mensaje nuevo", ChatRepositorio.obtenerMensajes(chat.getId()).get(3).getTexto());
        assertTrue(ChatRepositorio.obtenerMensajes(chat.getId()).get(3).esPropio());
    }

    @Test
    public void mensajesNoSeMezclanEntreConversaciones() {
        Conversacion primero = ChatRepositorio.obtenerConversaciones().get(0);
        Conversacion segundo = ChatRepositorio.obtenerConversaciones().get(1);
        assertTrue(ChatRepositorio.agregarMensaje(primero.getId(), "Mensaje nuevo", "18:30"));
        assertEquals(3, ChatRepositorio.obtenerMensajes(segundo.getId()).size());
        assertFalse(ChatRepositorio.agregarMensaje(primero.getId(), "  ", "18:30"));
    }

    @Test
    public void leerYEnviarActualizaVistaPreviaYOrden() {
        Conversacion chat = ChatRepositorio.obtenerConversaciones().get(1);
        assertEquals(1, chat.getMensajesSinLeer());
        ChatRepositorio.marcarComoLeida(chat.getId());
        assertEquals(0, chat.getMensajesSinLeer());

        assertTrue(ChatRepositorio.agregarMensaje(chat.getId(), "Nuevo mensaje", "18:30"));
        Conversacion actualizado = ChatRepositorio.obtenerConversaciones().get(0);
        assertEquals(chat.getId(), actualizado.getId());
        assertEquals("Nuevo mensaje", actualizado.getMensaje());
        assertEquals("18:30", actualizado.getHora());
        assertEquals(0, actualizado.getMensajesSinLeer());
    }

    @Test
    public void nuevaConversacionEmpiezaVaciaYSinMensajesDeEjemplo() {
        Conversacion nueva = ChatRepositorio.crearConversacion("  Ana   Pérez  ",
                Conversacion.Categoria.VENTA, "Sin mensajes");

        assertNotNull(nueva);
        assertEquals("Ana Pérez", nueva.getNombre());
        assertEquals(6, ChatRepositorio.obtenerConversaciones().size());
        assertEquals(nueva.getId(), ChatRepositorio.obtenerConversaciones().get(0).getId());
        assertTrue(ChatRepositorio.obtenerMensajes(nueva.getId()).isEmpty());
        assertEquals("Sin mensajes", nueva.getMensaje());
        assertTrue(ChatRepositorio.agregarMensaje(nueva.getId(), "Hola", "18:30"));
        assertEquals(1, ChatRepositorio.obtenerMensajes(nueva.getId()).size());
        assertNull(ChatRepositorio.crearConversacion("  ", Conversacion.Categoria.VENTA, "Sin mensajes"));
    }

    @Test
    public void cerrarSesionLimpiaLosMensajesLocales() {
        String id = ChatRepositorio.obtenerConversaciones().get(0).getId();
        ChatRepositorio.agregarMensaje(id, "Mensaje privado de prueba", "18:30");
        ChatRepositorio.reiniciar();

        assertTrue(ChatRepositorio.obtenerConversaciones().isEmpty());
        assertTrue(ChatRepositorio.obtenerMensajes(id).isEmpty());
        assertFalse(ChatRepositorio.agregarMensaje(id, "Otro mensaje", "18:30"));
    }
}
