package br.com.cinedesk.dao;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Cliente;
import br.com.cinedesk.util.ConexaoFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private static final String SELECT_BASE =
            "SELECT id_cliente, nome, cpf, telefone, email, ativo FROM cliente ";

    public void inserir(Cliente c) {
        String sql = "INSERT INTO cliente (nome, cpf, telefone, email, ativo) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, c);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao cadastrar cliente.", e);
        }
    }

    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao listar cliente.", e);
        }
        return lista;
    }

    public Cliente buscarPorId(int id) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE id_cliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao buscar cliente.", e);
        }
        return null;
    }

    public void atualizar(Cliente c) {
        String sql = "UPDATE cliente SET nome = ?, cpf = ?, telefone = ?, email = ?, ativo = ? WHERE id_cliente = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao atualizar cliente.", e);
        }
    }

    public void excluir(int id){
        String sql = "DELETE FROM cliente WHERE id_cliente = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir cliente.", e);
        }
    }

    // Parâmetros 1 a 5, na mesma ordem do INSERT e do UPDATE
    private void preencher(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setString(3, c.getTelefone());
        ps.setString(4, c.getEmail());
        ps.setBoolean(5, c.isAtivo());
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id_cliente"));
        c.setNome(rs.getString("nome"));
        c.setCpf(rs.getString("cpf"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setAtivo(rs.getBoolean("ativo"));
        return c;
    }

    public boolean existePorCpf(String cpf, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM cliente WHERE cpf = ? AND id_cliente <> ?";
        try(Connection con = ConexaoFactory.getConexao();
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, cpf);
            ps.setInt(2, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar CPF do cliente.", e);
        }
    }

    public boolean existePorEmail(String email, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM cliente WHERE email = ? AND id_cliente <> ?";
        try(Connection con = ConexaoFactory.getConexao();
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, email);
            ps.setInt(2, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar e-mail do cliente.", e);
        }
    }
}
