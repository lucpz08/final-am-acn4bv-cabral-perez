package com.example.tcg;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.gridlayout.widget.GridLayout;

import com.bumptech.glide.Glide;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    /** Clave del paquete que envía LoginActivity con el nombre del usuario. */
    public static final String EXTRA_NOMBRE_USUARIO = "nombre_usuario";

    private static final String TAG = "PokemonTCG";

    // Se crea en onCreate porque Volley necesita el Context, que no existe antes
    private PokemonTcgApi pokemonTcgApi;

    private int cantidadDeCartas = 0;
    private boolean cargandoAlbum = false;

    private GridLayout cardsGridLayout;
    private TextView nroCartasTextview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        pokemonTcgApi = new PokemonTcgApi(this);

        // Referencias de la interfaz
        cardsGridLayout = findViewById(R.id.cardsGridLayout);
        nroCartasTextview = findViewById(R.id.nroCartasTextview);

        // Navegación centralizada
        Navbar.configurar(this, R.id.albumButton);

        // Bienvenida solo al llegar desde el login (desde la barra inferior no hay paquete)
        mostrarBienvenida(getIntent().getExtras());

        // Cargar las cartas guardadas del usuario
        cargarAlbum();
    }

    private void mostrarBienvenida(Bundle paquete) {
        if (paquete == null) {
            return;
        }
        String nombre = paquete.getString(EXTRA_NOMBRE_USUARIO);
        if (nombre != null) {
            Toast.makeText(this, getString(R.string.bienvenida, nombre), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Si había una búsqueda en curso, no hace falta esperar la respuesta
        pokemonTcgApi.cancelarSolicitudes();
    }

    /** Trae el álbum del usuario desde Firestore (usuarios/{uid}/cartas). */
    private void cargarAlbum() {

        // Evitar varias solicitudes simultáneas
        if (cargandoAlbum) {
            return;
        }

        cargandoAlbum = true;

        nroCartasTextview.setText(R.string.cargando_cartas);
        nroCartasTextview.setTextColor(getColor(R.color.text_muted));
        nroCartasTextview.setOnClickListener(null);

        // Firestore ya responde en el hilo principal, no hace falta runOnUiThread
        AlbumRepositorio.obtenerCartas(Sesion.getUid(), new ResultadoCallback<List<Card>>() {

            @Override
            public void onExito(List<Card> cartas) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                cargandoAlbum = false;
                mostrarCartas(cartas);
            }

            @Override
            public void onError(Exception error) {
                Log.e(TAG, "Error al cargar el álbum desde Firestore", error);
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                cargandoAlbum = false;
                mostrarErrorCarga();
            }
        });
    }

    private void mostrarErrorCarga() {

        nroCartasTextview.setText(R.string.error_cargar_album_reintentar);
        nroCartasTextview.setTextColor(getColor(R.color.primary));

        // Permitir volver a consultar la base de datos
        nroCartasTextview.setOnClickListener(v -> cargarAlbum());

        Toast.makeText(this, R.string.error_cargar_album, Toast.LENGTH_SHORT).show();
    }

    private void mostrarCartas(List<Card> cards) {

        // Limpiar cartas anteriores
        cardsGridLayout.removeAllViews();

        // Agregar cartas recibidas
        for (Card card : cards) {
            cardsGridLayout.addView(crearImageViewDeCarta(card));
        }

        // Agregar el botón para buscar nuevas cartas
        cardsGridLayout.addView(crearSlotAgregarCarta());

        cantidadDeCartas = cards.size();

        actualizarContador();
    }

    private void mostrarBuscadorDeCartas() {

        View dialogView = LayoutInflater.from(this).inflate(
                R.layout.dialog_buscar_carta,
                null
        );

        EditText busquedaEditText =
                dialogView.findViewById(R.id.busquedaEditText);

        LinearLayout resultadosLayout =
                dialogView.findViewById(R.id.resultadosLayout);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.buscar_carta_titulo)
                .setView(dialogView)
                .setNegativeButton(R.string.cancelar, null)
                .create();

        View.OnClickListener buscar = v -> {

            String query = busquedaEditText
                    .getText()
                    .toString()
                    .trim();

            if (TextUtils.isEmpty(query)) {
                busquedaEditText.setError(
                        getString(R.string.error_busqueda_vacia)
                );
                return;
            }

            buscarCartas(query, resultadosLayout, dialog);
        };

        dialogView.findViewById(R.id.buscarButton)
                .setOnClickListener(buscar);

        dialog.show();
    }

    private void buscarCartas(
            String query,
            LinearLayout resultadosLayout,
            AlertDialog dialog
    ) {

        resultadosLayout.removeAllViews();

        // Padding de los mensajes de estado de la búsqueda (en píxeles, a partir de dimens.xml)
        int paddingEstado = getResources().getDimensionPixelSize(R.dimen.spacing_md);

        TextView cargando = new TextView(this);
        cargando.setText(R.string.buscando_cartas);
        cargando.setPadding(paddingEstado, paddingEstado, paddingEstado, paddingEstado);

        resultadosLayout.addView(cargando);

        // Volley responde en el hilo principal: se puede tocar la interfaz directamente
        pokemonTcgApi.searchCards(
                query,
                new PokemonTcgApi.CardsCallback() {

                    @Override
                    public void onSuccess(List<Card> cards) {

                        if (isFinishing()
                                || isDestroyed()
                                || !dialog.isShowing()) {
                            return;
                        }

                        resultadosLayout.removeAllViews();

                        if (cards == null || cards.isEmpty()) {

                            TextView sinResultados =
                                    new TextView(MainActivity.this);

                            sinResultados.setText(
                                    R.string.sin_resultados
                            );

                            sinResultados.setPadding(
                                    paddingEstado, paddingEstado, paddingEstado, paddingEstado
                            );

                            resultadosLayout.addView(sinResultados);
                            return;
                        }

                        for (Card card : cards) {

                            resultadosLayout.addView(
                                    crearFilaResultado(card, dialog)
                            );
                        }
                    }

                    @Override
                    public void onError(Exception e) {

                        Log.e(
                                TAG,
                                "Error al buscar cartas",
                                e
                        );

                        if (isFinishing()
                                || isDestroyed()
                                || !dialog.isShowing()) {
                            return;
                        }

                        resultadosLayout.removeAllViews();

                        TextView error =
                                new TextView(MainActivity.this);

                        error.setText(R.string.error_busqueda);

                        error.setTextColor(
                                getColor(R.color.primary)
                        );

                        error.setPadding(paddingEstado, paddingEstado, paddingEstado, paddingEstado);

                        resultadosLayout.addView(error);
                    }
                }
        );
    }

    private View crearFilaResultado(Card card, AlertDialog dialog) {

        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);

        int paddingVertical = getResources()
                .getDimensionPixelSize(R.dimen.spacing_sm);

        fila.setPadding(
                0,
                paddingVertical,
                0,
                paddingVertical
        );

        // Imagen de la carta
        ImageView imagen = new ImageView(this);

        LinearLayout.LayoutParams imagenParams =
                new LinearLayout.LayoutParams(
                        getResources().getDimensionPixelSize(
                                R.dimen.search_result_image_width
                        ),
                        getResources().getDimensionPixelSize(
                                R.dimen.search_result_image_height
                        )
                );

        imagenParams.setMarginEnd(
                getResources().getDimensionPixelSize(
                        R.dimen.search_result_image_margin_end
                )
        );

        imagen.setLayoutParams(imagenParams);
        imagen.setScaleType(ImageView.ScaleType.FIT_CENTER);

        Glide.with(this)
                .load(card.imageUrl)
                .placeholder(R.drawable.ic_card_placeholder)
                .error(R.drawable.ic_card_placeholder)
                .fallback(R.drawable.ic_card_placeholder)
                .into(imagen);

        // Nombre de la carta
        TextView nombre = new TextView(this);

        nombre.setText(card.name);

        nombre.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(
                        R.dimen.search_result_text_size
                )
        );

        fila.addView(imagen);
        fila.addView(nombre);

        // Agregar carta seleccionada
        fila.setOnClickListener(v -> {

            guardarCartaEnAlbum(card);

            dialog.dismiss();
        });

        return fila;
    }

    /** Guarda la carta en Firestore y, si se guardó bien, la muestra en la grilla. */
    private void guardarCartaEnAlbum(Card card) {

        AlbumRepositorio.agregarCarta(Sesion.getUid(), card, new ResultadoCallback<Card>() {

            @Override
            public void onExito(Card cartaGuardada) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                agregarCartaAlAlbum(cartaGuardada);
                Toast.makeText(MainActivity.this,
                        getString(R.string.carta_agregada, cartaGuardada.name),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception error) {
                Log.e(TAG, "Error al guardar la carta en Firestore", error);
                Toast.makeText(MainActivity.this, R.string.error_agregar_carta, Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Pide confirmación y quita la carta de Firestore y de la grilla. */
    private void confirmarQuitarCarta(Card card, View vistaDeCarta) {

        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.quitar_carta_confirmar, card.name))
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.quitar, (d, which) ->
                        AlbumRepositorio.quitarCarta(Sesion.getUid(), card.id, new ResultadoCallback<Void>() {

                            @Override
                            public void onExito(Void sinResultado) {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                cardsGridLayout.removeView(vistaDeCarta);
                                cantidadDeCartas--;
                                actualizarContador();
                                Toast.makeText(MainActivity.this,
                                        getString(R.string.carta_quitada, card.name),
                                        Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(Exception error) {
                                Log.e(TAG, "Error al quitar la carta de Firestore", error);
                                Toast.makeText(MainActivity.this, R.string.error_quitar_carta,
                                        Toast.LENGTH_LONG).show();
                            }
                        }))
                .show();
    }

    private void agregarCartaAlAlbum(Card card) {

        int indexDelSlotAgregar =
                cardsGridLayout.getChildCount() - 1;

        // Evitar errores si todavía no existe el botón +
        if (indexDelSlotAgregar < 0) {

            cardsGridLayout.addView(
                    crearSlotAgregarCarta()
            );

            indexDelSlotAgregar = 0;
        }

        cardsGridLayout.addView(
                crearImageViewDeCarta(card),
                indexDelSlotAgregar
        );

        cantidadDeCartas++;

        actualizarContador();
    }

    private void actualizarContador() {

        nroCartasTextview.setTextColor(
                getColor(R.color.text_muted)
        );

        // Con el álbum vacío se indica cómo empezar, en vez de mostrar "0 cartas"
        if (cantidadDeCartas == 0) {
            nroCartasTextview.setText(R.string.album_vacio);
        } else {
            nroCartasTextview.setText(
                    getString(
                            R.string.cantidad_cartas,
                            cantidadDeCartas
                    )
            );
        }

        // Desactivar reintento cuando ya cargó correctamente
        nroCartasTextview.setOnClickListener(null);

        Sesion.setCantidadCartas(cantidadDeCartas);
    }

    private ImageView crearImageViewDeCarta(Card card) {

        ImageView imageView = new ImageView(this);

        imageView.setLayoutParams(
                crearLayoutParamsDeSlot()
        );

        imageView.setScaleType(
                ImageView.ScaleType.FIT_CENTER
        );

        Glide.with(this)
                .load(card.imageUrl)
                .placeholder(R.drawable.ic_card_placeholder)
                .error(R.drawable.ic_card_placeholder)
                .fallback(R.drawable.ic_card_placeholder)
                .into(imageView);
        imageView.setContentDescription(card.name);

        imageView.setOnClickListener(v ->
                Toast.makeText(
                        MainActivity.this,
                        card.name,
                        Toast.LENGTH_SHORT
                ).show()
        );

        // Mantener presionada la carta para quitarla del álbum
        imageView.setOnLongClickListener(v -> {
            confirmarQuitarCarta(card, imageView);
            return true;
        });

        return imageView;
    }

    private View crearSlotAgregarCarta() {

        TextView slotAgregar = new TextView(this);

        slotAgregar.setLayoutParams(
                crearLayoutParamsDeSlot()
        );

        slotAgregar.setText(
                R.string.agregar_carta
        );

        slotAgregar.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(
                        R.dimen.add_slot_text_size
                )
        );

        slotAgregar.setTextColor(
                getColor(R.color.text_muted)
        );

        slotAgregar.setGravity(Gravity.CENTER);

        slotAgregar.setBackgroundResource(
                R.drawable.add_slot_background
        );

        slotAgregar.setOnClickListener(v ->
                mostrarBuscadorDeCartas()
        );

        return slotAgregar;
    }

    private GridLayout.LayoutParams crearLayoutParamsDeSlot() {

        GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

        params.width = getResources()
                .getDimensionPixelSize(R.dimen.card_width);

        params.height = getResources()
                .getDimensionPixelSize(R.dimen.card_height);

        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED,
                1f
        );

        int margin = getResources()
                .getDimensionPixelSize(R.dimen.spacing_xs);

        params.setMargins(
                margin,
                margin,
                margin,
                margin
        );

        params.setGravity(Gravity.CENTER);

        return params;
    }
}
