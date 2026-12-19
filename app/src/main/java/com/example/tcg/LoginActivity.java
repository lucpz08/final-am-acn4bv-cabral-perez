package com.example.tcg;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private FirebaseAuth auth;

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button registerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);

        loginButton.setOnClickListener(v -> iniciarSesion());
        registerButton.setOnClickListener(v -> crearCuenta());

        // Si ya hay una sesión iniciada en Firebase, se carga el perfil y se entra directo al álbum
        FirebaseUser usuarioActual = auth.getCurrentUser();
        if (usuarioActual != null) {
            setCargando(true);
            cargarPerfilYEntrar(usuarioActual);
        }
    }

    private void iniciarSesion() {
        if (!validarCampos()) return;

        setCargando(true);
        auth.signInWithEmailAndPassword(getEmail(), getPassword())
                .addOnCompleteListener(this, this::procesarResultado);
    }

    private void crearCuenta() {
        if (!validarCampos()) return;

        setCargando(true);
        auth.createUserWithEmailAndPassword(getEmail(), getPassword())
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, R.string.login_cuenta_creada, Toast.LENGTH_SHORT).show();
                    }
                    procesarResultado(task);
                });
    }

    private void procesarResultado(Task<AuthResult> task) {
        if (task.isSuccessful() && task.getResult().getUser() != null) {
            // Los botones siguen deshabilitados hasta que llegue el perfil de Firestore
            cargarPerfilYEntrar(task.getResult().getUser());
            return;
        }

        setCargando(false);

        Exception error = task.getException();
        int mensaje;
        if (error instanceof FirebaseAuthWeakPasswordException) {
            mensaje = R.string.login_error_password_corta;
        } else if (error instanceof FirebaseAuthUserCollisionException) {
            mensaje = R.string.login_error_cuenta_existente;
        } else if (error instanceof FirebaseAuthInvalidCredentialsException
                || error instanceof FirebaseAuthInvalidUserException) {
            mensaje = R.string.login_error_credenciales;
        } else if (error instanceof FirebaseNetworkException) {
            mensaje = R.string.login_error_red;
        } else {
            mensaje = R.string.login_error_generico;
        }
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    private boolean validarCampos() {
        String email = getEmail();

        if (email.isEmpty()) {
            emailEditText.setError(getString(R.string.login_error_empty));
            emailEditText.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError(getString(R.string.login_error_email));
            emailEditText.requestFocus();
            return false;
        }

        if (getPassword().isEmpty()) {
            passwordEditText.setError(getString(R.string.login_error_empty));
            passwordEditText.requestFocus();
            return false;
        }

        return true;
    }

    /** Trae (o crea) el documento del usuario en Firestore y recién ahí abre el álbum. */
    private void cargarPerfilYEntrar(FirebaseUser usuario) {
        UsuarioRepositorio.obtenerOCrear(usuario, new ResultadoCallback<Usuario>() {
            @Override
            public void onExito(Usuario perfil) {
                abrirAlbum(usuario, perfil);
            }

            @Override
            public void onError(Exception error) {
                // El login ya fue válido: se entra igual, con los datos por defecto
                Log.w(TAG, "No se pudo cargar el perfil desde Firestore", error);
                Toast.makeText(LoginActivity.this, R.string.error_cargar_perfil, Toast.LENGTH_LONG).show();
                abrirAlbum(usuario, null);
            }
        });
    }

    private void abrirAlbum(FirebaseUser usuario, Usuario perfil) {
        Sesion.iniciar(usuario, perfil);

        // El álbum usa este paquete para dar la bienvenida al entrar
        Bundle paquete = new Bundle();
        paquete.putString(MainActivity.EXTRA_NOMBRE_USUARIO, Sesion.getNombre());

        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtras(paquete);
        startActivity(intent);
        finish();
    }

    /** Deshabilita los botones mientras Firebase responde, para evitar doble click. */
    private void setCargando(boolean cargando) {
        loginButton.setEnabled(!cargando);
        registerButton.setEnabled(!cargando);
    }

    private String getEmail() {
        return emailEditText.getText().toString().trim();
    }

    private String getPassword() {
        return passwordEditText.getText().toString();
    }
}
