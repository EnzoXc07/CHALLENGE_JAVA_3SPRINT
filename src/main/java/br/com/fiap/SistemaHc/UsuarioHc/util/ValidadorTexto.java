package br.com.fiap.SistemaHc.UsuarioHc.util;

public class ValidadorTexto {
    public boolean validarTexto(String conteudo) {
        return conteudo != null && !conteudo.trim().isEmpty();
    }
}
