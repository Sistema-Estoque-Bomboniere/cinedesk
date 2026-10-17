package br.com.cinedesk.dao;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Funcionario;
import br.com.cinedesk.util.ConexaoFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class FuncionarioDAO {

    public boolean existeFuncionario() {
        String sql = "SELECT COUNT(*) FROM funcionario";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1) > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar funcionarios cadastrados.", e);
        }
    }

    public void inserir(Funcionario funcionario) {
        String sql = "INSERT INTO funcionario (nome, login, senha) VALUES (?, ?, ?)";

        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, funcionario.getNome());
            ps.setString(2, funcionario.getLogin());
            ps.setString(3, funcionario.getSenhaHash());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao cadastrar funcionário.", e);
        }
    }

    public Optional<Funcionario> buscarPorLogin(String login) {
        String sql = "SELECT id_funcionario, nome, login, senha, ativo FROM funcionario WHERE login = ?";

        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Funcionario f = new Funcionario();
                    f.setId(rs.getInt("id_funcionario"));
                    f.setNome(rs.getString("nome"));
                    f.setLogin(rs.getString("login"));
                    f.setSenhaHash(rs.getString("senha"));
                    f.setAtivo(rs.getBoolean("ativo"));
                    return Optional.of(f);
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar funcionário.", e);
        }
    }
}
