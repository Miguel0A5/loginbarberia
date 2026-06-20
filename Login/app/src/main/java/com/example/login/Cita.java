package com.example.login;

public class Cita {
    public String id;
    public String servicio;
    public String barbero;
    public String fecha;
    public String hora;

    // El constructor vacío es OBLIGATORIO para que Firebase pueda leer los datos
    public Cita() {
    }

    public Cita(String id, String servicio, String barbero, String fecha, String hora) {
        this.id = id;
        this.servicio = servicio;
        this.barbero = barbero;
        this.fecha = fecha;
        this.hora = hora;
    }
}