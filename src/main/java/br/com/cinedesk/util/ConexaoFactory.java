package br.com.cinedesk.util;

import br.com.cinedesk.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexaoFactory {
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream entrada = ConexaoFactory.class.getResourceAsStream("/db.properties")){
            if (entrada == null){
                throw new PersistenciaException("Arquivo db.properties não encontrado em src/main/resources. Copie o db.properties.example e coloque sua senha.", null);
            }
            CONFIG.load(entrada);
        } catch (IOException e) {
            throw new PersistenciaException("Nao foi possivel encontrar o arquivo db.properties",e);
        }
    }

    private ConexaoFactory(){
    }

    public static Connection getConexao() throws SQLException{
        return DriverManager.getConnection(CONFIG.getProperty("db.url"), CONFIG.getProperty("db.usuario"), CONFIG.getProperty("db.senha"));
    }
}
