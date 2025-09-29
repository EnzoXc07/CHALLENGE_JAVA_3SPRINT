package view;

import br.com.fiap.SistemaHc.dao.ConsultaDAO;
import br.com.fiap.SistemaHc.dao.DatabaseConnection;
import br.com.fiap.SistemaHc.model.Consulta;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;

public class SistemaHC {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ConsultaDAO consultaDAO = new ConsultaDAO();

        try {
            int opcao = -1;
            do {
                System.out.println("\n=== SISTEMA DE ORGANIZAÇÃO PARA IDOSOS ===");
                System.out.println("1 - Cadastrar consulta");
                System.out.println("2 - Listar consultas");
                System.out.println("3 - Confirmar consulta por ID");
                System.out.println("4 - Deletar consulta por ID");
                System.out.println("0 - Sair");
                System.out.print("Escolha: ");
                String line = sc.nextLine();
                if (line.isBlank()) continue;
                try {
                    opcao = Integer.parseInt(line);
                } catch (NumberFormatException nfe) {
                    System.out.println("Opção inválida.");
                    continue;
                }

                switch (opcao) {
                    case 1 -> cadastrarConsulta(sc, consultaDAO);
                    case 2 -> listarConsultas(consultaDAO);
                    case 3 -> confirmarConsulta(sc, consultaDAO);
                    case 4 -> deletarConsulta(sc, consultaDAO);
                    case 0 -> System.out.println("Encerrando...");
                    default -> System.out.println("Opção inválida!");
                }
            } while (opcao != 0);
        } catch (Exception e) {
            System.err.println("Erro durante a execução: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.fecharConexao();
            sc.close();
        }
    }

    private static void cadastrarConsulta(Scanner sc, ConsultaDAO dao) {
        try {
            System.out.print("Tipo da consulta: ");
            String tipo = sc.nextLine();

            System.out.print("Data (yyyy-mm-dd): ");
            LocalDate data = LocalDate.parse(sc.nextLine());

            System.out.print("Horário (HH:mm): ");
            LocalTime horario = LocalTime.parse(sc.nextLine());

            System.out.print("Local: ");
            String local = sc.nextLine();

            System.out.print("Observações: ");
            String obs = sc.nextLine();

            System.out.print("Confirmada? (s/n): ");
            boolean confirmada = sc.nextLine().trim().equalsIgnoreCase("s");

            Consulta consulta = new Consulta(0, tipo, data, horario, local, obs);
            consulta.setConfirmada(confirmada);

            dao.salvar(consulta);
            System.out.println("✓ Consulta cadastrada com ID: " + consulta.getId());
        } catch (Exception e) {
            System.err.println("Erro ao cadastrar: " + e.getMessage());
        }
    }

    private static void listarConsultas(ConsultaDAO dao) {
        List<Consulta> consultas = dao.listarTodas();
        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta encontrada.");
        } else {
            consultas.forEach(System.out::println);
        }
    }

    private static void confirmarConsulta(Scanner sc, ConsultaDAO dao) {
        try {
            System.out.print("ID da consulta a confirmar: ");
            int id = Integer.parseInt(sc.nextLine());
            if (dao.confirmarConsulta(id)) {
                System.out.println("✓ Consulta confirmada!");
            } else {
                System.out.println("Consulta não encontrada ou já confirmada.");
            }
        } catch (NumberFormatException nfe) {
            System.out.println("ID inválido.");
        } catch (Exception e) {
            System.err.println("Erro ao confirmar: " + e.getMessage());
        }
    }

    private static void deletarConsulta(Scanner sc, ConsultaDAO dao) {
        try {
            System.out.print("ID da consulta a deletar: ");
            int id = Integer.parseInt(sc.nextLine());
            dao.deletar(id);
            System.out.println("✓ Consulta deletada (se existia).");
        } catch (NumberFormatException nfe) {
            System.out.println("ID inválido.");
        } catch (Exception e) {
            System.err.println("Erro ao deletar: " + e.getMessage());
        }
    }
}
