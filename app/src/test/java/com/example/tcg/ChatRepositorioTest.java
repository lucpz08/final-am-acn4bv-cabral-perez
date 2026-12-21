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

        assertTrue(ChatRepositorio.agregarMensaje(chat.getId(), "Mensaje nuevo"));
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
        assertTrue(ChatRepositorio.agregarMensaje(primero.getId(), "Mensaje nuevo"));
        assertEquals(3, ChatRepositorio.obtenerMensajes(segundo.getId()).size());
        assertFalse(ChatRepositorio.agregarMensaje(primero.getId(), "  "));
    }

    @Test
    public void cerrarSesionLimpiaLosMensajesLocales() {
        String id = ChatRepositorio.obtenerConversaciones().get(0).getId();
        ChatRepositorio.agregarMensaje(id, "Mensaje privado de prueba");
        ChatRepositorio.reiniciar();

        assertTrue(ChatRepositorio.obtenerConversaciones().isEmpty());
        assertTrue(ChatRepositorio.obtenerMensajes(id).isEmpty());
        assertFalse(ChatRepositorio.agregarMensaje(id, "Otro mensaje"));
    }
}
