package com.example.login;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class PerfilFragment extends Fragment {

    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;

    public PerfilFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // 2. Configurar Google Sign In para poder limpiar la sesión del dispositivo
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);

        // 3. Vincular los componentes del diseño XML
        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        Button btnSignOut = view.findViewById(R.id.btnEditProfile); // Usamos tu botón existente

        // Cambiar el texto del botón para que diga Cerrar Sesión en lugar de Editar Perfil
        if (btnSignOut != null) {
            btnSignOut.setText("Cerrar Sesión");
            btnSignOut.setOnClickListener(v -> cerrarSesion(view));
        }

        // 4. Mostrar los datos del usuario actual
        if (currentUser != null) {
            if (currentUser.getDisplayName() != null) {
                tvProfileName.setText(currentUser.getDisplayName());
            }
            if (currentUser.getEmail() != null) {
                tvProfileEmail.setText(currentUser.getEmail());
            }
        }
    }

    private void cerrarSesion(View view) {
        // A. Cerrar sesión en Firebase
        mAuth.signOut();

        // B. Cerrar sesión en Google (Esto limpia la cuenta guardada en el teléfono para esta app)
        mGoogleSignInClient.signOut().addOnCompleteListener(requireActivity(), task -> {
            Toast.makeText(getContext(), "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();

            // C. Redirigir al usuario de vuelta a la pantalla de Inicio (nav_inicio)
            Navigation.findNavController(view).navigate(R.id.nav_inicio);
        });
    }
}