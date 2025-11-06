package br.com.fiap.SistemaHc.ConsultasHc.dao;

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


    public static void criarTabelas() {
        try (Statement stmt = conexao.createStatement()) {

            // 1️⃣ Criar tabela usuarios
            try {
                String criarUsuarios =
                        "BEGIN\n" +
                                "  EXECUTE IMMEDIATE 'CREATE TABLE usuarios (\n" +
                                "      id NUMBER PRIMARY KEY,\n" +
                                "      nome VARCHAR2(100) NOT NULL\n" +
                                "  )';\n" +
                                "EXCEPTION\n" +
                                "  WHEN OTHERS THEN\n" +
                                "    IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF;\n" +
                                "END;";
                stmt.execute(criarUsuarios);
                System.out.println("Tabela usuarios verificada.");
            } catch (SQLException e) {
                System.err.println("Tabela usuarios já existe ou erro: " + e.getMessage());
            }

            // 2️⃣ Criar sequence usuarios_seq
            try {
                String criarUsuariosSeq =
                        "BEGIN\n" +
                                "  EXECUTE IMMEDIATE 'CREATE SEQUENCE usuarios_seq START WITH 1 INCREMENT BY 1';\n" +
                                "EXCEPTION\n" +
                                "  WHEN OTHERS THEN\n" +
                                "    IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF;\n" +
                                "END;";
                stmt.execute(criarUsuariosSeq);
                System.out.println("Sequence usuarios_seq verificada.");
            } catch (SQLException e) {
                System.err.println("Sequence usuarios_seq já existe ou erro: " + e.getMessage());
            }

            // 3️⃣ Criar trigger usuarios_bi
            try {
                String criarUsuariosTrigger =
                        "BEGIN\n" +
                                "  EXECUTE IMMEDIATE '\n" +
                                "    CREATE OR REPLACE TRIGGER usuarios_bi\n" +
                                "    BEFORE INSERT ON usuarios\n" +
                                "    FOR EACH ROW\n" +
                                "    BEGIN\n" +
                                "      :NEW.id := usuarios_seq.NEXTVAL;\n" +
                                "    END;';\n" +
                                "EXCEPTION\n" +
                                "  WHEN OTHERS THEN\n" +
                                "    IF SQLCODE = -4080 THEN NULL; ELSE RAISE; END IF;\n" +
                                "END;";
                stmt.execute(criarUsuariosTrigger);
                System.out.println("Trigger usuarios_bi verificada.");
            } catch (SQLException e) {
                System.err.println("Trigger usuarios_bi já existe ou erro: " + e.getMessage());
            }

            // 4️⃣ Criar tabela consultas
            try {
                String criarConsultas =
                        "BEGIN\n" +
                                "  EXECUTE IMMEDIATE 'CREATE TABLE consultas (\n" +
                                "      id NUMBER PRIMARY KEY,\n" +
                                "      tipo VARCHAR2(50) NOT NULL,\n" +
                                "      data DATE NOT NULL,\n" +
                                "      horario VARCHAR2(10) NOT NULL,\n" +
                                "      local VARCHAR2(100) NOT NULL,\n" +
                                "      observacoes VARCHAR2(255),\n" +
                                "      confirmada CHAR(1) CHECK (confirmada IN (''S'', ''N'')),\n" +
                                "      usuario_id NUMBER,\n" +
                                "      CONSTRAINT fk_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)\n" +
                                "  )';\n" +
                                "EXCEPTION\n" +
                                "  WHEN OTHERS THEN\n" +
                                "    IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF;\n" +
                                "END;";
                stmt.execute(criarConsultas);
                System.out.println("Tabela consultas verificada.");
            } catch (SQLException e) {
                System.err.println("Tabela consultas já existe ou erro: " + e.getMessage());
            }

            // 5️⃣ Criar sequence consultas_seq
            try {
                String criarSequence =
                        "BEGIN\n" +
                                "  EXECUTE IMMEDIATE 'CREATE SEQUENCE consultas_seq START WITH 1 INCREMENT BY 1';\n" +
                                "EXCEPTION\n" +
                                "  WHEN OTHERS THEN\n" +
                                "    IF SQLCODE = -955 THEN NULL; ELSE RAISE; END IF;\n" +
                                "END;";
                stmt.execute(criarSequence);
                System.out.println("Sequence consultas_seq verificada.");
            } catch (SQLException e) {
                System.err.println("Sequence consultas_seq já existe ou erro: " + e.getMessage());
            }

            // 6️⃣ Criar trigger consultas_bi
            try {
                String criarTrigger =
                        "BEGIN\n" +
                                "  EXECUTE IMMEDIATE '\n" +
                                "    CREATE OR REPLACE TRIGGER consultas_bi\n" +
                                "    BEFORE INSERT ON consultas\n" +
                                "    FOR EACH ROW\n" +
                                "    BEGIN\n" +
                                "      :NEW.id := consultas_seq.NEXTVAL;\n" +
                                "    END;';\n" +
                                "EXCEPTION\n" +
                                "  WHEN OTHERS THEN\n" +
                                "    IF SQLCODE = -4080 THEN NULL; ELSE RAISE; END IF;\n" +
                                "END;";
                stmt.execute(criarTrigger);
                System.out.println("Trigger consultas_bi verificada.");
            } catch (SQLException e) {
                System.err.println("Trigger consultas_bi já existe ou erro: " + e.getMessage());
            }

            System.out.println("✓ Estrutura completa do banco verificada com sucesso!");

        } catch (SQLException e) {
            System.err.println("Erro geral ao criar tabelas: " + e.getMessage());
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
