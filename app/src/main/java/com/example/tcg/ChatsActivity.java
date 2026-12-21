package com.example.tcg;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;


public class ChatsActivity extends AppCompatActivity {

    private LinearLayout conversationsContainer;

    private Button filterAllButton;
    private Button filterTradesButton;
    private Button filterClaimsButton;
    private Button filterSalesButton;
    private static final String STATE_FILTRO = "filtro_chats";
    private Conversacion.Categoria filtroActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chats);
        InsetsPantalla.aplicar(this, findViewById(R.id.main), false);

        // Referencias a los elementos de la interfaz
        conversationsContainer = findViewById(R.id.conversationsContainer);

        filterAllButton = findViewById(R.id.filterAllButton);
        filterTradesButton = findViewById(R.id.filterTradesButton);
        filterClaimsButton = findViewById(R.id.filterClaimsButton);
        filterSalesButton = findViewById(R.id.filterSalesButton);

        // Inicialización
        ChatRepositorio.inicializar(
                getString(R.string.mensaje_ejemplo_saludo),
                getString(R.string.mensaje_ejemplo_respuesta));
        configurarFiltros();

        // Navegación centralizada
        Navbar.configurar(this, R.id.chatsButton);

        // Botón para nueva conversación
        configurarNuevaConversacion();

        // Conservar el filtro si Android recrea la Activity.
        if (savedInstanceState != null) {
            String filtro = savedInstanceState.getString(STATE_FILTRO);
            if (filtro != null) {
                filtroActivo = Conversacion.Categoria.valueOf(filtro);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Al volver de un chat, reflejar el último mensaje, horario y no leídos.
        mostrarConversaciones(filtroActivo);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (filtroActivo != null) {
            outState.putString(STATE_FILTRO, filtroActivo.name());
        }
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

        filtroActivo = filtro;
        // Limpiar la lista anterior
        conversationsContainer.removeAllViews();

        int cantidadMostrada = 0;

        for (Conversacion conversacion : ChatRepositorio.obtenerConversaciones()) {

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
        String nombreCompleto = conversacion.getNombre().trim();
        String[] partes = nombreCompleto.split("\\s+");
        String iniciales = partes[0].isEmpty() ? "" : primeraLetra(partes[0]);
        if (partes.length > 1) {
            iniciales += primeraLetra(partes[1]);
        } else if (partes[0].codePointCount(0, partes[0].length()) > 1) {
            int inicio = partes[0].offsetByCodePoints(0, 1);
            iniciales += primeraLetra(partes[0].substring(inicio));
        }
        avatar.setText(iniciales.toUpperCase(java.util.Locale.getDefault()));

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
        fila.setOnClickListener(v -> abrirConversacion(conversacion));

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


    private String primeraLetra(String texto) {
        return texto.substring(0, texto.offsetByCodePoints(0, 1));
    }

    private void abrirConversacion(Conversacion conversacion) {
        Intent intent = new Intent(this, ConversationActivity.class);
        // Conservamos el envío del objeto Serializable dentro de un Bundle.
        Bundle paquete = new Bundle();
        paquete.putSerializable(ConversationActivity.EXTRA_CONVERSACION, conversacion);
        intent.putExtras(paquete);
        startActivity(intent);
    }

    private void configurarNuevaConversacion() {
        findViewById(R.id.newChatButton).setOnClickListener(v -> mostrarDialogoNuevaConversacion());
    }

    private void mostrarDialogoNuevaConversacion() {
        View contenido = getLayoutInflater().inflate(R.layout.dialog_nueva_conversacion, null);
        EditText nombreEditText = contenido.findViewById(R.id.nuevoChatNombre);
        Spinner categoriasSpinner = contenido.findViewById(R.id.nuevoChatCategoria);

        Conversacion.Categoria[] categorias = Conversacion.Categoria.values();
        List<String> etiquetas = new ArrayList<>();
        for (Conversacion.Categoria categoria : categorias) {
            etiquetas.add(getString(categoria.etiquetaRes));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, etiquetas);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categoriasSpinner.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.chats_new)
                .setView(contenido)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.chat_crear, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String nombre = nombreEditText.getText().toString().trim();
                    if (nombre.isEmpty()) {
                        nombreEditText.setError(getString(R.string.error_nombre_vacio));
                        return;
                    }
                    Conversacion nueva = ChatRepositorio.crearConversacion(nombre,
                            categorias[categoriasSpinner.getSelectedItemPosition()],
                            getString(R.string.chat_sin_mensajes));
                    if (nueva == null) {
                        Toast.makeText(this, R.string.error_abrir_conversacion, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    dialog.dismiss();
                    Toast.makeText(this, R.string.chat_creado, Toast.LENGTH_SHORT).show();

                    // Restablecer el filtro para que el nuevo chat siempre sea visible al regresar.
                    mostrarConversaciones(null);
                    abrirConversacion(nueva);
                }));

        dialog.show();
    }
}
