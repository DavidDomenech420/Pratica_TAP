package com.acme.salas.model;

public class Reserva {

    private int id;
    private int salaId;
    private String fecha;       // formato yyyy-MM-dd
    private String horaInicio;  // formato HH:mm
    private String horaFin;     // formato HH:mm
    private String email;
    private String motivo;

    public Reserva(int id, int salaId, String fecha, String horaInicio, String horaFin, String email, String motivo) {
        this.id = id;
        this.salaId = salaId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.email = email;
        this.motivo = motivo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getSalaId() { return salaId; }
    public void setSalaId(int salaId) { this.salaId = salaId; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }
    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
