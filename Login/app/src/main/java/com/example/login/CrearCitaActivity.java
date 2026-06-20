package com.example.login;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CrearCitaActivity extends AppCompatActivity {

    private Spinner spinnerServicio, spinnerBarbero;
    private EditText etFecha, etHora;
    private Button btnConfirmarCita;

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_cita);

        // 1. Vincular componentes
        spinnerServicio = findViewById(R.id.spinnerServicio);
        spinnerBarbero = findViewById(R.id.spinnerBarbero);
        etFecha = findViewById(R.id.etFecha);
        etHora = findViewById(R.id.etHora);
        btnConfirmarCita = findViewById(R.id.btnConfirmarCita);

        // 2. Llenar los Spinners (Listas desplegables)
        configurarSpinners();

        // 3. Configurar Selectores de Fecha y Hora
        configurarSelectoresFechaHora();

        // 4. Configurar el botón de guardar en Firebase
        btnConfirmarCita.setOnClickListener(v -> guardarCita());
    }

    private void configurarSpinners() {
        List<String> servicios = new ArrayList<>();
        servicios.add("Corte de Cabello Clásico");
        servicios.add("Corte de Barba + Toalla Caliente");
        servicios.add("Combo (Cabello + Barba)");
        servicios.add("Tinte");

        ArrayAdapter<String> adapterServicio = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, servicios);
        adapterServicio.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerServicio.setAdapter(adapterServicio);

        List<String> barberos = new ArrayList<>();
        barberos.add("Nico (Especialista en degradados)");
        barberos.add("Javier (Especialista en barba)");
        barberos.add("Miguel Ángel");

        ArrayAdapter<String> adapterBarbero = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, barberos);
        adapterBarbero.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBarbero.setAdapter(adapterBarbero);
    }

    private void configurarSelectoresFechaHora() {
        // Bloquear el teclado manual para obligar a usar el selector
        etFecha.setFocusable(false);
        etFecha.setClickable(true);
        etHora.setFocusable(false);
        etHora.setClickable(true);

        // Al hacer clic en el campo de Fecha
        etFecha.setOnClickListener(v -> {
            Calendar calendario = Calendar.getInstance();
            int anio = calendario.get(Calendar.YEAR);
            int mes = calendario.get(Calendar.MONTH);
            int dia = calendario.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(CrearCitaActivity.this,
                    (view, year, monthOfYear, dayOfMonth) -> {
                        // Mes empieza en 0, así que le sumamos 1
                        String fechaSeleccionada = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
                        etFecha.setText(fechaSeleccionada);
                    }, anio, mes, dia);

            // Bloquear fechas del pasado (hoy es el día mínimo)
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
        });

        // Al hacer clic en el campo de Hora
        etHora.setOnClickListener(v -> {
            Calendar calendario = Calendar.getInstance();
            int hora = calendario.get(Calendar.HOUR_OF_DAY);
            int minuto = calendario.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(CrearCitaActivity.this,
                    (view, hourOfDay, minute) -> {
                        // Dar formato AM / PM
                        String amPm = (hourOfDay >= 12) ? "PM" : "AM";
                        int horaFormato12 = (hourOfDay == 0 || hourOfDay == 12) ? 12 : hourOfDay % 12;

                        // Agregar un 0 a la izquierda si los minutos son menores a 10 (ej. 10:05)
                        String minutoStr = (minute < 10) ? "0" + minute : String.valueOf(minute);

                        String horaSeleccionada = horaFormato12 + ":" + minutoStr + " " + amPm;
                        etHora.setText(horaSeleccionada);
                    }, hora, minuto, false); // "false" es para formato 12 horas (AM/PM)
            timePickerDialog.show();
        });
    }

    private void guardarCita() {
        String fecha = etFecha.getText().toString().trim();
        String hora = etHora.getText().toString().trim();
        String servicioSeleccionado = spinnerServicio.getSelectedItem().toString();
        String barberoSeleccionado = spinnerBarbero.getSelectedItem().toString();

        if (fecha.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, "Por favor selecciona una fecha y una hora", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            mDatabase = FirebaseDatabase.getInstance().getReference("citas").child(userId);
            String citaId = mDatabase.push().getKey();

            Cita nuevaCita = new Cita(citaId, servicioSeleccionado, barberoSeleccionado, fecha, hora);

            if (citaId != null) {
                mDatabase.child(citaId).setValue(nuevaCita)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(CrearCitaActivity.this, "¡Cita agendada con éxito!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> Toast.makeText(CrearCitaActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        } else {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
        }
    }
}