package view;


import br.com.fiap.SistemaHc.UsuarioHc.Servico.FormatadorTexto;
import br.com.fiap.SistemaHc.UsuarioHc.Servico.LeitorAudio;
import br.com.fiap.SistemaHc.UsuarioHc.model.Texto;

public class InterfaceAcessibildade {
    private FormatadorTexto formatador = new FormatadorTexto();
    private LeitorAudio leitor = new LeitorAudio();

    public void aplicarAcessibildade(Texto texto) {
        this.formatador.aumentarFonte(texto, 4);
        this.leitor.lerTextoEmAudio(String.valueOf(texto));
    }
}
