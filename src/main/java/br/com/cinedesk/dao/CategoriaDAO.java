package br.com.cinedesk.dao;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Categoria;
import br.com.cinedesk.util.ConexaoFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    public void inserir(Categoria c ) {
        String SQL = "INSERT INTO categoria_produto (nome) VALUES (?)";
        try(Connection con = ConexaoFactory.getConexao();
            PreparedStatement ps = con.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, c.getNome());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()){
                if (rs.next()) c.setId(rs.getInt(1));
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao cadastrar categoria.", e);
        }
    }

    public List<Categoria> listar() {
        List<Categoria> lista = new ArrayList<>();
        String SQL = "SELECT id_categoria_produto, nome FROM categoria_produto ORDER BY nome";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao listar categorias.", e);
        }
        return lista;
    }

    public Categoria buscarPorId(int id) {
        String sql = "SELECT id_categoria_produto, nome FROM categoria_produto WHERE id_categoria_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao buscar categoria.", e);
        }
        return null;
    }

    public void atualizar(Categoria c) {
        String sql = "UPDATE categoria_produto SET nome = ? WHERE id_categoria_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setInt(2, c.getId());
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao atualizar categoria.", e);
        }
    }

    public void excluir(int id) {
        String sql = "DELETE FROM categoria_produto WHERE id_categoria_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao excluir categoria.", e);
        }
    }

    private Categoria mapear(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("id_categoria_produto"));
        c.setNome(rs.getString("nome"));
        return c;
    }
}