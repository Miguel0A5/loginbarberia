package com.example.login;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
// IMPORTANTES: Añade estas tres importaciones para controlar la navegación
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Conservamos la gestión de márgenes automáticos de Android Studio
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 👇 AQUÍ EMPIEZAN LAS MODIFICACIONES DE NAVEGACIÓN 👇

        // 1. Buscamos el contenedor de fragmentos que pusimos en el activity_main.xml
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            // 2. Extraemos el controlador encargado de hacer los cambios de pantalla
            NavController navController = navHostFragment.getNavController();

            // 3. Buscamos tu barra inferior de color azul metálico
            BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

            // 4. Los unimos para que la barra sepa a dónde redirigir al pulsar un icono
            NavigationUI.setupWithNavController(bottomNav, navController);
        }
    }
}