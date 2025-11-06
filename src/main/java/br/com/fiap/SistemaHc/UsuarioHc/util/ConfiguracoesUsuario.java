package br.com.fiap.SistemaHc.UsuarioHc.util;

import java.util.Scanner;

public class ConfiguracoesUsuario {
    private int tamanhoFontePreferido;
    private boolean usarLeituraAudio;
    private boolean usarLeituraLibras;

    public ConfiguracoesUsuario() {
        this.configurarPeloUsuario();
    }

    public void configurarPeloUsuario() {
        Scanner scanner = new Scanner(System.in);
        boolean entradaValida = false;

        while(!entradaValida) {
            try {
                System.out.print("Digite o tamanho de fonte preferido (8–72): ");
                int tamanho = Integer.parseInt(scanner.nextLine());
                if (tamanho >= 8 && tamanho <= 72) {
                    this.tamanhoFontePreferido = tamanho;
                    entradaValida = true;
                } else {
                    System.out.println("Tamanho inválido. Tente novamente.");
                }
            } catch (NumberFormatException var4) {
                System.out.println("Valor inválido. Digite apenas números.");
            }
        }

        entradaValida = false;

        while(!entradaValida) {
            System.out.print("Ativar leitura em áudio? (sim/não): ");
            String resposta = scanner.nextLine().trim().toLowerCase();
            if (!resposta.equals("sim") && !resposta.equals("s")) {
                if (!resposta.equals("nao") && !resposta.equals("não") && !resposta.equals("n")) {
                    System.out.println("Resposta inválida. Tente novamente.");
                } else {
                    this.usarLeituraAudio = false;
                    entradaValida = true;
                }
            } else {
                this.usarLeituraAudio = true;
                entradaValida = true;
            }
        }

        entradaValida = false;

        while(!entradaValida) {
            System.out.print("Ativar leitura em libras? (sim/não): ");
            String resposta = scanner.nextLine().trim().toLowerCase();
            if (!resposta.equals("sim") && !resposta.equals("s")) {
                if (!resposta.equals("nao") && !resposta.equals("não") && !resposta.equals("n")) {
                    System.out.println("Resposta inválida. Tente novamente.");
                } else {
                    this.usarLeituraLibras = false;
                    entradaValida = true;
                }
            } else {
                this.usarLeituraLibras = true;
                entradaValida = true;
            }
        }

        System.out.println("\n✔ Configuração concluída!\n");
    }

    public int getTamanhoFontePreferido() {
        return this.tamanhoFontePreferido;
    }

    public boolean isUsarLeituraAudio() {
        return this.usarLeituraAudio;
    }

    public boolean isUsarLeituraLibras() {
        return this.usarLeituraLibras;
    }

    public void exibirConfiguracoes() {
        int var10001 = this.tamanhoFontePreferido;
        System.out.println("Tamanho da Fonte: " + var10001);
        String var1 = this.usarLeituraAudio ? "Ativada" : "Desativada";
        System.out.println("Leitura em Áudio: " + var1);
        System.out.println("Leitura em Libras: " + (this.usarLeituraLibras ? "Ativado" : "Desativada"));
    }
}
