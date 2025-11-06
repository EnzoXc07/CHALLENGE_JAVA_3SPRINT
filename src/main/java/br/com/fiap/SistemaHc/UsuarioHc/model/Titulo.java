package br.com.fiap.SistemaHc.UsuarioHc.model;

public class Titulo extends Texto {
    private boolean negrito;

    public Titulo(String conteudo, String fonte, int tamanhoFonte, boolean negrito) {
        super(conteudo, fonte, tamanhoFonte);
        this.negrito = negrito;
    }

    public boolean isNegrito() {
        return this.negrito;
    }

    public void setNegrito(boolean negrito) {
        this.negrito = negrito;
    }
}
