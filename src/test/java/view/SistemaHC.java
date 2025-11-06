package view;

import br.com.fiap.SistemaHc.UsuarioHc.Servico.LeitorAudio;
import br.com.fiap.SistemaHc.UsuarioHc.Servico.FormatadorTexto;
import br.com.fiap.SistemaHc.UsuarioHc.dao.UsuarioDAO;
import br.com.fiap.SistemaHc.ConsultasHc.dao.ConsultaDAO;
import br.com.fiap.SistemaHc.ConsultasHc.dao.DatabaseConnection;
import br.com.fiap.SistemaHc.UsuarioHc.model.ParagrafoLibras;
import br.com.fiap.SistemaHc.UsuarioHc.model.Titulo;
import br.com.fiap.SistemaHc.UsuarioHc.model.Usuario;
import br.com.fiap.SistemaHc.ConsultasHc.model.Consulta;
import br.com.fiap.SistemaHc.UsuarioHc.util.ConfiguracoesUsuario;
import br.com.fiap.SistemaHc.UsuarioHc.util.ValidadorTexto;
import view.InterfaceAcessibildade;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class SistemaHC {

    private static Connection conexao;
    private static UsuarioDAO usuarioDAO;
    private static ConsultaDAO consultaDAO;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            conexao = DatabaseConnection.getConnection();

            // Inicializa DAOs
            usuarioDAO = new UsuarioDAO(conexao);
            consultaDAO = new ConsultaDAO(conexao);

            // Cria as tabelas e estruturas
            criarTabelas();

            boolean rodando = true;
            while (rodando) {
                System.out.println("\n=== MENU ===");
                System.out.println("0 - Configurar Interface");
                System.out.println("1 - Cadastrar usuário");
                System.out.println("2 - Cadastrar consulta");
                System.out.println("3 - Listar consultas");
                System.out.println("4 - Atualizar consulta");
                System.out.println("5 - Excluir consulta");
                System.out.println("6 - Sair");
                System.out.print("Escolha: ");
                String opcao = sc.nextLine();

                switch (opcao) {
                    case "0": configuracoesUsuario(); break;
                    case "1": cadastrarUsuario(); break;
                    case "2": cadastrarConsulta(); break;
                    case "3": listarConsultas(); break;
                    case "4": atualizarConsulta(); break;
                    case "5": excluirConsulta(); break;
                    case "6": rodando = false; break;
                    default: System.out.println("Opção inválida!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.fecharConexao();
            sc.close();
        }
    }

    private static void configuracoesUsuario() {
        Titulo titulo = new Titulo("Acessibilidade é importante", "Arial", 14, false);
        ParagrafoLibras paragrafo = new ParagrafoLibras("Esse sistema ajuda pessoas com deficiência visual.", "Verdana", 12, true);
        ConfiguracoesUsuario config = new ConfiguracoesUsuario();
        config.exibirConfiguracoes();
        FormatadorTexto formatador = new FormatadorTexto();
        LeitorAudio leitor = new LeitorAudio();
        ValidadorTexto validador = new ValidadorTexto();
        InterfaceAcessibildade interfaceUI = new InterfaceAcessibildade();
        if (validador.validarTexto(titulo.getConteudo())) {
            formatador.destacarNegrito(titulo);
            leitor.lerTextoEmAudio(String.valueOf(titulo));
        }

        if (validador.validarTexto(paragrafo.getConteudo())) {
            formatador.aumentarFonte(paragrafo, 3);
            leitor.lerTextoEmAudio(String.valueOf(paragrafo));
        }

        paragrafo.traduzirParaLibras();
        interfaceUI.aplicarAcessibildade(paragrafo);
        System.out.println("Tamanho da fonte do título: " + titulo.getTamanhoFonte());
        System.out.println("Título em negrito? " + titulo.isNegrito());
        System.out.println("Tamanho da fonte do parágrafo: " + paragrafo.getTamanhoFonte());
    }

    // --- Cadastrar usuário ---
    private static void cadastrarUsuario() {
        System.out.print("Nome do usuário: ");
        String nome = sc.nextLine().trim();

        if (nome.isEmpty()) {
            System.out.println("Nome não pode ser vazio!");
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNome(nome);

        try {
            usuarioDAO.salvar(usuario);
            System.out.println("✓ Usuário cadastrado com ID: " + usuario.getId());
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }

    // --- Cadastrar consulta ---
    private static void cadastrarConsulta() {
        System.out.print("Tipo de consulta: ");
        String tipo = sc.nextLine().trim();
        LocalDate data = lerData();
        LocalTime horario = lerHora();

        System.out.print("Local: ");
        String local = sc.nextLine().trim();
        System.out.print("Observações: ");
        String obs = sc.nextLine().trim();

        boolean confirmada = lerConfirmada();
        int usuarioId = lerUsuarioId();

        Consulta consulta = new Consulta();
        consulta.setTipo(tipo);
        consulta.setData(data);
        consulta.setHorario(horario);
        consulta.setLocal(local);
        consulta.setObservacoes(obs);
        consulta.setConfirmada(confirmada);
        consulta.setUsuarioId(usuarioId);

        try {
            consultaDAO.salvar(consulta);
            System.out.println("✓ Consulta cadastrada com ID: " + consulta.getId());
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }

    // --- Listar consultas ---
    private static void listarConsultas() {
        try {
            List<Consulta> lista = consultaDAO.listarTodos();
            if (lista.isEmpty()) {
                System.out.println("Nenhuma consulta cadastrada.");
            } else {
                for (Consulta c : lista) {
                    System.out.printf("ID: %d | Tipo: %s | Data: %s | Hora: %s | Local: %s | Confirmada: %s | UsuárioID: %d\n",
                            c.getId(),
                            c.getTipo(),
                            c.getData(),
                            c.getHorario(),
                            c.getLocal(),
                            c.isConfirmada() ? "S" : "N",
                            c.getUsuarioId());
                }
            }
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }

    // --- Atualizar consulta ---
    private static void atualizarConsulta() {
        int id = lerConsultaId();
        try {
            List<Consulta> lista = consultaDAO.listarTodos();
            Consulta c = lista.stream().filter(cons -> cons.getId() == id).findFirst().orElse(null);
            if (c == null) {
                System.out.println("Consulta não encontrada!");
                return;
            }

            System.out.print("Novo tipo (" + c.getTipo() + "): ");
            String tipo = sc.nextLine().trim();
            if (!tipo.isEmpty()) c.setTipo(tipo);

            LocalDate data = lerData("Nova data (" + c.getData() + "): ");
            if (data != null) c.setData(data);

            LocalTime horario = lerHora("Novo horário (" + c.getHorario() + "): ");
            if (horario != null) c.setHorario(horario);

            System.out.print("Novo local (" + c.getLocal() + "): ");
            String local = sc.nextLine().trim();
            if (!local.isEmpty()) c.setLocal(local);

            System.out.print("Novas observações (" + c.getObservacoes() + "): ");
            String obs = sc.nextLine().trim();
            if (!obs.isEmpty()) c.setObservacoes(obs);

            boolean confirmada = lerConfirmada("Confirmada (" + (c.isConfirmada() ? "S" : "N") + "): ");
            c.setConfirmada(confirmada);

            consultaDAO.salvar(c); // Pode-se criar um método "atualizar" no DAO para update real
            System.out.println("✓ Consulta atualizada!");
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }

    // --- Excluir consulta ---
    private static void excluirConsulta() {
        int id = lerConsultaId();
        try {
            consultaDAO.excluir(id); // Criar método excluir(int id) no DAO
            System.out.println("✓ Consulta excluída!");
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
        }
    }

    // --- Métodos auxiliares de leitura ---
    private static LocalDate lerData() { return lerData("Data (YYYY-MM-DD): "); }
    private static LocalDate lerData(String prompt) {
        LocalDate data = null;
        while (data == null) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) return null;
            try { data = LocalDate.parse(input); }
            catch (DateTimeParseException e) { System.out.println("Data inválida! Use o formato YYYY-MM-DD."); }
        }
        return data;
    }

    private static LocalTime lerHora() { return lerHora("Horário (HH:MM): "); }
    private static LocalTime lerHora(String prompt) {
        LocalTime hora = null;
        while (hora == null) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) return null;
            try { hora = LocalTime.parse(input); }
            catch (DateTimeParseException e) { System.out.println("Hora inválida! Use HH:MM."); }
        }
        return hora;
    }

    private static boolean lerConfirmada() { return lerConfirmada("Confirmada (S/N): "); }
    private static boolean lerConfirmada(String prompt) {
        String confirmada = "";
        while (!confirmada.equals("S") && !confirmada.equals("N")) {
            System.out.print(prompt);
            confirmada = sc.nextLine().trim().toUpperCase();
            if (!confirmada.equals("S") && !confirmada.equals("N")) System.out.println("Digite apenas S ou N!");
        }
        return confirmada.equals("S");
    }

    private static int lerUsuarioId() {
        int usuarioId = -1;
        while (usuarioId < 1) {
            System.out.print("ID do usuário: ");
            String input = sc.nextLine().trim();
            try { usuarioId = Integer.parseInt(input); }
            catch (NumberFormatException e) { System.out.println("Digite apenas números!"); }
        }
        return usuarioId;
    }

    private static int lerConsultaId() {
        int id = -1;
        while (id < 1) {
            System.out.print("ID da consulta: ");
            String input = sc.nextLine().trim();
            try { id = Integer.parseInt(input); }
            catch (NumberFormatException e) { System.out.println("Digite apenas números!"); }
        }
        return id;
    }

    // --- Criar tabelas ---
    private static void criarTabelas() {
        br.com.fiap.SistemaHc.ConsultasHc.dao.DatabaseConnection.criarTabelas();
    }
}
