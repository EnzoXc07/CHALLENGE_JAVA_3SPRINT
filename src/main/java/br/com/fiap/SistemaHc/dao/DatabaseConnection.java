package br.com.fiap.SistemaHc.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {


    private static final String URL = "jdbc:oracle:thin:@oracle.fiap.com.br:1521:ORCL";
    private static final String USUARIO = "rm563379";
    private static final String SENHA = "180107";


    private static Connection conexao;
    private static boolean tabelasCriadas = false;

    static {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver Oracle não encontrado", e);
        }
    }


    public static synchronized Connection getConnection() {
        try {
            if (conexao == null || conexao.isClosed()) {
                conexao = DriverManager.getConnection(URL, USUARIO, SENHA);

                if (!tabelasCriadas) {
                    criarTabelas();
                    tabelasCriadas = true;
                }
            }
            return conexao;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar com o Oracle: " + e.getMessage(), e);
        }
    }


    private static void criarTabelas() {
        String script =
                "BEGIN\n" +
                        "  EXECUTE IMMEDIATE 'CREATE TABLE consultas (\n" +
                        "      id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,\n" +
                        "      tipo VARCHAR2(100) NOT NULL,\n" +
                        "      data DATE NOT NULL,\n" +
                        "      horario VARCHAR2(5) NOT NULL,\n" +
                        "      local VARCHAR2(200) NOT NULL,\n" +
                        "      observacoes VARCHAR2(1000),\n" +
                        "      confirmada NUMBER(1) DEFAULT 0\n" +
                        "  )';\n" +
                        "EXCEPTION\n" +
                        "  WHEN OTHERS THEN\n" +
                        "    IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF;\n" +
                        "END;";

        try (Statement stmt = conexao.createStatement()) {
            stmt.execute(script);
            System.out.println("✓ Estrutura do banco verificada com sucesso!");
        } catch (SQLException e) {

            System.err.println("Aviso ao criar tabela (pode já existir): " + e.getMessage());
        }
    }


    public static synchronized void fecharConexao() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
                conexao = null;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}
