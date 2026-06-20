package com.example.login;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CitasFragment extends Fragment {

    private DatabaseReference mDatabase;
    private TextView tvCitaHeader, tvCitaFecha, tvCitaHora;

    public CitasFragment() {
        // Constructor público vacío requerido
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_citas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Vincular los TextViews de tu tarjeta del XML
        tvCitaHeader = view.findViewById(R.id.tvCitaHeader);
        tvCitaFecha = view.findViewById(R.id.tvCitaFecha);
        tvCitaHora = view.findViewById(R.id.tvCitaHora);

        // 2. Configurar el botón para abrir CrearCitaActivity
        Button btnNewCita = view.findViewById(R.id.btnNewCita);
        if (btnNewCita != null) {
            btnNewCita.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), CrearCitaActivity.class);
                startActivity(intent);
            });
        }

        // 3. Cargar la última cita desde Firebase en tiempo real
        cargarUltimaCita();
    }

    private void cargarUltimaCita() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();

            // Apuntamos a las citas de este usuario y le pedimos solo el último registro
            mDatabase = FirebaseDatabase.getInstance().getReference("citas").child(userId);
            mDatabase.limitToLast(1).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        for (DataSnapshot childSnapshot : snapshot.getChildren()) {
                            Cita cita = childSnapshot.getValue(Cita.class);
                            if (cita != null) {
                                // Pintar los datos reales obtenidos de Firebase en tu interfaz gráfica
                                tvCitaHeader.setText(cita.servicio + " con " + cita.barbero);
                                tvCitaFecha.setText("Fecha: " + cita.fecha);
                                tvCitaHora.setText("Hora: " + cita.hora);
                            }
                        }
                    } else {
                        // Si el usuario no tiene ninguna cita guardada aún
                        tvCitaHeader.setText("No tienes citas agendadas");
                        tvCitaFecha.setText("Agenda una nueva cita abajo.");
                        tvCitaHora.setText("");
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    tvCitaHeader.setText("Error al cargar datos");
                }
            });
        } else {
            tvCitaHeader.setText("Inicia sesión para ver tus citas");
            tvCitaFecha.setText("");
            tvCitaHora.setText("");
        }
    }
}
