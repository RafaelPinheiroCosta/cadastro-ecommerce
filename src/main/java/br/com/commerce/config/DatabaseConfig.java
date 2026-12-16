package br.com.commerce.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    private final String url = "jdbc:mysql://127.0.0.1:3306/commerce";
    private final String usuario = "commerce";
    private final String senha = "fael4190";

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
