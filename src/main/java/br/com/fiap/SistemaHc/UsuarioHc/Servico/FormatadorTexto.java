package br.com.fiap.SistemaHc.UsuarioHc.Servico;

import br.com.fiap.SistemaHc.UsuarioHc.model.Texto;
import br.com.fiap.SistemaHc.UsuarioHc.model.Titulo;

public class FormatadorTexto {

    // Coloca texto em negrito (exemplo simples com marcadores)
    public static String destacaNegrito(String texto) {
        return "**" + texto + "**";
    }

    // Coloca texto em itálico
    public static String destacaItalico(String texto) {
        return "*" + texto + "*";
    }

    // Simula sublinhado
    public static String destacaSublinhado(String texto) {
        return "__" + texto + "__";
    }

    public void aumentarFonte(Texto texto, int incremento) {
        int novoTamanho = texto.getTamanhoFonte() + incremento;
        texto.setTamanhoFonte(novoTamanho);
    }

    public void destacarNegrito(Texto texto) {
        if (texto instanceof Titulo) {
            ((Titulo)texto).setNegrito(true);
        }

    }
}
