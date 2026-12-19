package com.example.tcg;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ChatsActivity extends AppCompatActivity {

    private LinearLayout conversationsContainer;

    private Button filterAllButton;
    private Button filterTradesButton;
    private Button filterClaimsButton;
    private Button filterSalesButton;

    private final List<Conversacion> conversaciones = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chats);

        // Referencias a los elementos de la interfaz
        conversationsContainer = findViewById(R.id.conversationsContainer);

        filterAllButton = findViewById(R.id.filterAllButton);
        filterTradesButton = findViewById(R.id.filterTradesButton);
        filterClaimsButton = findViewById(R.id.filterClaimsButton);
        filterSalesButton = findViewById(R.id.filterSalesButton);

        // Inicialización
        cargarConversaciones();
        configurarFiltros();

        // Navegación centralizada
        Navbar.configurar(this, R.id.chatsButton);

        // Botón para nueva conversación
        configurarNuevaConversacion();

        // Mostrar todas las conversaciones inicialmente (null = sin filtro)
        mostrarConversaciones(null);
    }

    private void cargarConversaciones() {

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

    private void configurarFiltros() {

        filterAllButton.setOnClickListener(v ->
                mostrarConversaciones(null));

        filterTradesButton.setOnClickListener(v ->
                mostrarConversaciones(Conversacion.Categoria.INTERCAMBIO));

        filterClaimsButton.setOnClickListener(v ->
                mostrarConversaciones(Conversacion.Categoria.CLAIM));

        filterSalesButton.setOnClickListener(v ->
                mostrarConversaciones(Conversacion.Categoria.VENTA));
    }

    /** @param filtro categoría a mostrar; null muestra todas. */
    private void mostrarConversaciones(Conversacion.Categoria filtro) {

        // Limpiar la lista anterior
        conversationsContainer.removeAllViews();

        int cantidadMostrada = 0;

        for (Conversacion conversacion : conversaciones) {

            // Mostrar solamente la categoría seleccionada
            if (filtro != null && conversacion.getCategoria() != filtro) {
                continue;
            }

            agregarConversacion(conversacion);
            cantidadMostrada++;
        }

        // Mensaje si no hay conversaciones
        if (cantidadMostrada == 0) {

            TextView vacio = new TextView(this);
            vacio.setText(R.string.chats_empty);
            vacio.setGravity(Gravity.CENTER);
            vacio.setTextColor(getColor(R.color.text_muted));
            int paddingHorizontal = getResources().getDimensionPixelSize(R.dimen.spacing_md);
            int paddingVertical = getResources().getDimensionPixelSize(R.dimen.chats_empty_padding_vertical);
            vacio.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, paddingVertical);

            conversationsContainer.addView(vacio);
        }

        actualizarBotones(filtro);
    }


    private void agregarConversacion(Conversacion conversacion) {

        // Cargar el diseño XML de cada conversación
        View fila = getLayoutInflater().inflate(
                R.layout.item_conversacion,
                conversationsContainer,
                false
        );

        TextView avatar = fila.findViewById(R.id.chatAvatar);
        TextView nombre = fila.findViewById(R.id.chatName);
        TextView categoria = fila.findViewById(R.id.chatCategory);
        TextView mensaje = fila.findViewById(R.id.chatLastMessage);
        TextView hora = fila.findViewById(R.id.chatTime);
        TextView noLeidos = fila.findViewById(R.id.chatUnreadCount);

        // Cargar los datos
        nombre.setText(conversacion.getNombre());
        mensaje.setText(conversacion.getMensaje());
        hora.setText(conversacion.getHora());

        // Categoría
        categoria.setText(conversacion.getCategoria().etiquetaRes);

        // Iniciales del avatar
        String[] partes = conversacion.getNombre().split(" ");

        String iniciales = partes[0].substring(0, 1);

        if (partes.length > 1) {
            iniciales += partes[1].substring(0, 1);
        } else if (partes[0].length() > 1) {
            iniciales += partes[0].substring(1, 2);
        }

        avatar.setText(iniciales.toUpperCase());

        // Cada conversación trae su color de avatar (definido en colors.xml)
        int colorAvatar = getColor(conversacion.getColorAvatarRes());

        android.graphics.drawable.GradientDrawable fondoAvatar =
                new android.graphics.drawable.GradientDrawable();

        fondoAvatar.setShape(
                android.graphics.drawable.GradientDrawable.OVAL
        );

        fondoAvatar.setColor(colorAvatar);
        avatar.setBackground(fondoAvatar);

        // Contador de mensajes sin leer
        int cantidad = conversacion.getMensajesSinLeer();

        if (cantidad > 0) {
            noLeidos.setVisibility(View.VISIBLE);
            noLeidos.setText(String.valueOf(cantidad));
            hora.setTextColor(getColor(R.color.primary));
        } else {
            noLeidos.setVisibility(View.GONE);
            hora.setTextColor(getColor(R.color.text_muted));
        }

        // Abrir conversación
        fila.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ChatsActivity.this,
                    ConversationActivity.class
            );

            // Se envía la conversación completa en un paquete (Bundle)
            Bundle paquete = new Bundle();
            paquete.putSerializable(ConversationActivity.EXTRA_CONVERSACION, conversacion);
            intent.putExtras(paquete);

            startActivity(intent);
        });

        conversationsContainer.addView(fila);

        // Separador
        View separador = new View(this);
        separador.setBackgroundColor(getColor(R.color.border));

        LinearLayout.LayoutParams separadorParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        getResources().getDimensionPixelSize(R.dimen.divider_height)
                );

        separadorParams.setMargins(
                getResources().getDimensionPixelSize(R.dimen.divider_inset_start),
                0,
                getResources().getDimensionPixelSize(R.dimen.spacing_sm_md),
                0
        );

        conversationsContainer.addView(separador, separadorParams);
    }


    private void actualizarBotones(Conversacion.Categoria filtro) {

        Button[] botones = {
                filterAllButton,
                filterTradesButton,
                filterClaimsButton,
                filterSalesButton
        };

        // Mismo orden que los botones; null corresponde a "Todos"
        Conversacion.Categoria[] categorias = {
                null,
                Conversacion.Categoria.INTERCAMBIO,
                Conversacion.Categoria.CLAIM,
                Conversacion.Categoria.VENTA
        };

        for (int i = 0; i < botones.length; i++) {

            boolean seleccionado = categorias[i] == filtro;

            // Color de fondo según el filtro activo
            botones[i].setBackgroundTintList(
                    ColorStateList.valueOf(
                            getColor(seleccionado
                                    ? R.color.primary
                                    : R.color.surface)
                    )
            );

            // Color del texto según el filtro activo
            botones[i].setTextColor(
                    getColor(seleccionado
                            ? R.color.white
                            : R.color.text_muted)
            );
        }
    }


    private void configurarNuevaConversacion() {

        findViewById(R.id.newChatButton).setOnClickListener(v ->
                Toast.makeText(
                        this,
                        R.string.chats_new,
                        Toast.LENGTH_SHORT
                ).show()
        );
    }

}
