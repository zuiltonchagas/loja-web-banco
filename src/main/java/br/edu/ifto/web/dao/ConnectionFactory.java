package br.edu.ifto.web.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Cria conexões JDBC com o PostgreSQL. Configuração por variáveis de ambiente (com padrões para uso local). */
public class ConnectionFactory {

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }

    public Connection getConnection() {
        String host = env("DB_HOST", "localhost");
        String port = env("DB_PORT", "5432");
        String database = env("DB_NAME", "loja");
        String user = env("DB_USER", "aluno");
        String password = env("DB_PASSWORD", "aluno123");
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        try {
            // Garante o registro do driver quando o WAR roda dentro do Tomcat.
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados", e);
        }
    }
}
