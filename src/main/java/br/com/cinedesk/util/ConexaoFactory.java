package br.com.cinedesk.util;

import br.com.cinedesk.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexaoFactory {
    private static Properties config;

    private ConexaoFactory(){
    }

    private static Properties carregarConfig() {

        if (config != null){
            return config;
        }

        try (InputStream entrada = ConexaoFactory.class.getResourceAsStream("/db.properties")){
            if (entrada == null){
                throw new PersistenciaException("Arquivo db.properties não encontrado em src/main/resources. Copie o db.properties.example e coloque sua senha.", null);
            }
            Properties props = new Properties();
            props.load(entrada);
            config = props;
            return config;
        } catch (IOException e) {
            throw new PersistenciaException("Nao foi possivel ler o arquivo db.properties",e);
        }
    }



    public static Connection getConexao() throws SQLException{
        Properties cfg = carregarConfig();
        return DriverManager.getConnection(cfg.getProperty("db.url"), cfg.getProperty("db.usuario"), cfg.getProperty("db.senha"));
    }
}
