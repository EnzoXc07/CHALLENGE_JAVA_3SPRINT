package br.com.fiap.SistemaHc.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Consulta {
    private int id;
    private String tipo;
    private LocalDate data;
    private LocalTime horario;
    private String local;
    private String observacoes;
    private boolean confirmada;

    public Consulta() {
        this.confirmada = false;
    }

    public Consulta(int id, String tipo, LocalDate data, LocalTime horario, String local, String observacoes) {
        this.id = id;
        this.tipo = tipo;
        this.data = data;
        this.horario = horario;
        this.local = local;
        this.observacoes = observacoes;
        this.confirmada = false;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("Tipo da consulta não pode ser vazio");
        }
        this.tipo = tipo.trim();
    }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) {
        if (data == null) throw new IllegalArgumentException("Data não pode ser nula");
        this.data = data;
    }

    public LocalTime getHorario() { return horario; }
    public void setHorario(LocalTime horario) { this.horario = horario; }

    public String getLocal() { return local; }
    public void setLocal(String local) {
        if (local == null || local.trim().isEmpty()) {
            throw new IllegalArgumentException("Local não pode ser vazio");
        }
        this.local = local.trim();
    }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public boolean isConfirmada() { return confirmada; }
    public void setConfirmada(boolean confirmada) { this.confirmada = confirmada; }

    public boolean estaVencida() {
        return data.isBefore(LocalDate.now());
    }

    public boolean ehParaHoje() {
        return data.equals(LocalDate.now());
    }

    public String getStatus() {
        if (confirmada) return "CONFIRMADA";
        if (estaVencida()) return "VENCIDA";
        if (ehParaHoje()) return "PARA HOJE";
        return "AGENDADA";
    }

    @Override
    public String toString() {
        DateTimeFormatter dataFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter horaFormat = DateTimeFormatter.ofPattern("HH:mm");

        return String.format("Consulta %d: %s em %s às %s - %s [%s]",
                id,
                tipo,
                data != null ? data.format(dataFormat) : "N/D",
                horario != null ? horario.format(horaFormat) : "N/D",
                local != null ? local : "N/D",
                getStatus());
    }
}
