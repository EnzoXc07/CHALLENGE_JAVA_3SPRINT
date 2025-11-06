package br.com.fiap.SistemaHc.ConsultasHc.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Consulta {
    private int id;
    private String tipo;
    private LocalDate data;
    private LocalTime horario;
    private String local;
    private String observacoes;
    private boolean confirmada;
    private int usuarioId;

    public Consulta(String tipo, LocalDate data, LocalTime horario, String local,
                    String observacoes, boolean confirmada, int usuarioId) {
        this.tipo = tipo;
        this.data = data;
        this.horario = horario;
        this.local = local;
        this.observacoes = observacoes;
        this.confirmada = confirmada;
        this.usuarioId = usuarioId;
    }

    public Consulta() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHorario() { return horario; }
    public void setHorario(LocalTime horario) { this.horario = horario; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public boolean isConfirmada() { return confirmada; }
    public void setConfirmada(boolean confirmada) { this.confirmada = confirmada; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
}
