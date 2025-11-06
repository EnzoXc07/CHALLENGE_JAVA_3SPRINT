package br.com.fiap.SistemaHc.UsuarioHc.model;

public class ParagrafoLibras extends Texto {
    private boolean traducaoLibrasAtivada;

    public ParagrafoLibras(String conteudo, String fonte, int tamanhoFonte, boolean traducaoLibrasAtivada) {
        super(conteudo, fonte, tamanhoFonte);
        this.traducaoLibrasAtivada = traducaoLibrasAtivada;
    }

    public boolean isTraducaoLibrasAtivada() {
        return this.traducaoLibrasAtivada;
    }

    public void setTraducaoLibrasAtivada(boolean traducaoLibrasAtivada) {
        this.traducaoLibrasAtivada = traducaoLibrasAtivada;
    }

    public void traduzirParaLibras() {
        if (this.traducaoLibrasAtivada) {
            System.out.println("[Libras] Tradução para Libras do conteúdo: " + this.getConteudo());
        } else {
            System.out.println("[Texto] O conteúdo não está disponível em Libras.");
        }

    }
}