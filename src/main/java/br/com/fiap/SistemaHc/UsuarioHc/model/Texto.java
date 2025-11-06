package br.com.fiap.SistemaHc.UsuarioHc.model;

public class Texto {
    private String conteudo;
    private String fonte;
    private int tamanhoFonte;

    public Texto(String conteudo, String fonte, int tamanhoFonte) {
        this.conteudo = conteudo;
        this.fonte = fonte;
        this.tamanhoFonte = tamanhoFonte;
    }

    public String getConteudo() {
        return this.conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    public String getFonte() {
        return this.fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }

    public int getTamanhoFonte() {
        return this.tamanhoFonte;
    }

    public void setTamanhoFonte(int tamanhoFonte) {
        this.tamanhoFonte = tamanhoFonte;
    }
}
