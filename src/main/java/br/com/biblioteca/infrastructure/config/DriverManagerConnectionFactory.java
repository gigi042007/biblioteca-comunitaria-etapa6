package br.com.biblioteca.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Lê a configuração local e concentra a criação de conexões JDBC. */
public final class DriverManagerConnectionFactory implements ConnectionFactory {
    private final String url;
    private final String usuario;
    private final String senha;

    public DriverManagerConnectionFactory(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    public static DriverManagerConnectionFactory fromClasspath() {
        Properties properties = new Properties();
        try (InputStream input = DriverManagerConnectionFactory.class.getResourceAsStream("/db.properties")) {
            if (input == null) throw new IllegalStateException("Copie db.properties.example para db.properties e configure o MySQL.");
            properties.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível ler db.properties.", ex);
        }
        String password = properties.getProperty("db.password", "").trim();
        if (password.equals("ALTERE_A_SENHA")) throw new IllegalStateException("Configure a senha do MySQL em db.properties.");
        return new DriverManagerConnectionFactory(properties.getProperty("db.url"),
                properties.getProperty("db.user"), password);
    }

    @Override
    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
