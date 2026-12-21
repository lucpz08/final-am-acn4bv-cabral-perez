package com.example.tcg;

import android.widget.ImageButton;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.BundleCompat;

import java.util.Date;

public class ConversationActivity extends AppCompatActivity {

    /** Clave del paquete que envía ChatsActivity con la conversación a mostrar. */
    public static final String EXTRA_CONVERSACION = "conversacion";

    private LinearLayout messagesContainer;
    private ScrollView messagesScrollView;
    private EditText messageEditText;
    private Conversacion conversacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversation);
        InsetsPantalla.aplicar(this, findViewById(R.id.main), true);

        TextView conversationName = findViewById(R.id.conversationName);
        TextView conversationCategory = findViewById(R.id.conversationCategory);

        messagesContainer = findViewById(R.id.messagesContainer);
        messagesScrollView = findViewById(R.id.messagesScrollView);
        messageEditText = findViewById(R.id.messageEditText);

        Button sendMessageButton = findViewById(R.id.sendMessageButton);
        ImageButton backButton = findViewById(R.id.backButton);

        // Recuperar la conversación que llega en el paquete desde ChatsActivity
        Bundle paquete = getIntent().getExtras();
        Conversacion recibida = paquete != null
                ? BundleCompat.getSerializable(paquete, EXTRA_CONVERSACION, Conversacion.class)
                : null;

        // Resolver por ID: el Bundle identifica el chat, el repositorio conserva su estado.
        conversacion = recibida != null ? ChatRepositorio.buscar(recibida.getId()) : null;

        if (conversacion == null) {
            // No debería pasar: sin conversación no hay nada que mostrar
            Toast.makeText(this, R.string.error_abrir_conversacion, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        conversationName.setText(conversacion.getNombre());
        conversationCategory.setText(conversacion.getCategoria().nombreRes);

        ChatRepositorio.marcarComoLeida(conversacion.getId());
        mostrarHistorial();

        // Volver a la lista de chats
        backButton.setOnClickListener(v -> finish());

        // Enviar mensaje
        sendMessageButton.setOnClickListener(v -> enviarMensaje());
    }

    private void mostrarHistorial() {
        messagesContainer.removeAllViews();
        for (MensajeChat mensaje : ChatRepositorio.obtenerMensajes(conversacion.getId())) {
            agregarMensaje(mensaje.getTexto(), mensaje.esPropio());
        }
    }

    private void agregarMensaje(String texto, boolean propio) {

        // Contenedor de la burbuja
        LinearLayout fila = new LinearLayout(this);
        fila.setGravity(propio ? Gravity.END : Gravity.START);
        int paddingFila = getResources().getDimensionPixelSize(R.dimen.message_row_padding_vertical);
        fila.setPadding(0, paddingFila, 0, paddingFila);

        LinearLayout.LayoutParams filaParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        fila.setLayoutParams(filaParams);

        // Texto del mensaje
        TextView mensaje = new TextView(this);
        mensaje.setText(texto);
        mensaje.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.subtitle_text_size));
        mensaje.setTextColor(
                getColor(propio ? R.color.white : R.color.text)
        );
        int paddingHorizontal = getResources().getDimensionPixelSize(R.dimen.message_bubble_padding_horizontal);
        int paddingVertical = getResources().getDimensionPixelSize(R.dimen.message_bubble_padding_vertical);
        mensaje.setPadding(paddingHorizontal, paddingVertical, paddingHorizontal, paddingVertical);

        // Fondo redondeado
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(
                getColor(propio ? R.color.primary : R.color.surface)
        );
        fondo.setCornerRadius(getResources().getDimension(R.dimen.message_bubble_radius));

        mensaje.setBackground(fondo);

        LinearLayout.LayoutParams mensajeParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        mensajeParams.width = getResources()
                .getDisplayMetrics().widthPixels * 3 / 4;

        mensaje.setLayoutParams(mensajeParams);

        fila.addView(mensaje);
        messagesContainer.addView(fila);

        // Desplazar hasta el último mensaje
        messagesScrollView.post(() ->
                messagesScrollView.fullScroll(ScrollView.FOCUS_DOWN)
        );
    }

    private void enviarMensaje() {

        String texto = messageEditText.getText().toString().trim();

        // Evitar mensajes vacíos
        if (texto.isEmpty()) {
            messageEditText.setError(getString(R.string.error_mensaje_vacio));
            return;
        }

        String hora = android.text.format.DateFormat.getTimeFormat(this).format(new Date());
        if (!ChatRepositorio.agregarMensaje(conversacion.getId(), texto, hora)) {
            Toast.makeText(this, R.string.error_abrir_conversacion, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        agregarMensaje(texto, true);

        // Limpiar el campo
        messageEditText.setText("");
    }
}
