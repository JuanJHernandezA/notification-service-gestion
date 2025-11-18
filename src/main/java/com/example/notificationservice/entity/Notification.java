package com.example.notificationservice.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idPsicologo;

    @Column(nullable = false)
    private Long idCliente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private String message;

    public Notification() {
    }

    public Notification(Long idPsicologo, Long idCliente, LocalDate fecha, String message) {
        this.idPsicologo = idPsicologo;
        this.idCliente = idCliente;
        this.fecha = fecha;
        this.message = message;
    }

    // Getters y setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdPsicologo() {
        return idPsicologo;
    }

    public void setIdPsicologo(Long idPsicologo) {
        this.idPsicologo = idPsicologo;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", idPsicologo=" + idPsicologo +
                ", idCliente=" + idCliente +
                ", fecha=" + fecha +
                ", message=" +message +
                '}';
    }
}
