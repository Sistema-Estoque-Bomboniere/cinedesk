package br.com.cinedesk.dao;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.util.ConexaoFactory;
import br.com.cinedesk.model.Categoria;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_produto, p.nome, p.descricao, p.quantidade, p.preco_unitario, " +
                    "p.estoque_minimo, p.ativo, c.id_categoria_produto AS categoria_id, c.nome AS categoria_nome " +
                    "FROM produto p JOIN categoria_produto c ON c.id_categoria_produto = p.id_categoria_produto ";

    public void inserir(Produto p) {
        String sql = "INSERT INTO produto (nome, descricao, id_categoria_produto, quantidade, " +
                "preco_unitario, estoque_minimo, ativo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao cadastrar produto.", e);
        }
    }

    public List<Produto> listar() {
        List<Produto> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY p.nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao listar produto.", e);
        }
        return lista;
    }

    public Produto buscarPorId(int id) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE p.id_produto = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao buscar produto.", e);
        }
        return null;
    }

    public void atualizar(Produto p) {
        String sql = "UPDATE produto SET nome = ?, descricao = ?, id_categoria_produto = ?, quantidade = ?, " +
                "preco_unitario = ?, estoque_minimo = ?, ativo = ? WHERE id_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, p);
            ps.setInt(8, p.getId());
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Erro ao atualizar produto.", e);
        }
    }

    public void excluir(int id){
        String sql = "DELETE FROM produto WHERE id_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }catch (SQLIntegrityConstraintViolationException e){
            throw new PersistenciaException("Este produto possui movimentações de estoque e não pode ser excluído.", e);
        }catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir produto.", e);
        }
    }

    public void desativar(int id) {
        String sql = "UPDATE produto SET ativo = ? WHERE id_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, false);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao desativar produto.", e);
        }
    }

    // Parâmetros 1 a 7, na mesma ordem do INSERT e do UPDATE
    private void preencher(PreparedStatement ps, Produto p) throws SQLException {
        ps.setString(1, p.getNome());
        ps.setString(2, p.getDescricao());
        ps.setInt(3, p.getCategoria().getId());
        ps.setInt(4, p.getQuantidade());
        ps.setBigDecimal(5, p.getPrecoUnitario());
        ps.setInt(6, p.getEstoqueMinimo());
        ps.setBoolean(7, p.isAtivo());
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Categoria c = new Categoria();
        c.setId(rs.getInt("categoria_id"));
        c.setNome(rs.getString("categoria_nome"));

        Produto p = new Produto();
        p.setId(rs.getInt("id_produto"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setCategoria(c);
        p.setQuantidade(rs.getInt("quantidade"));
        p.setPrecoUnitario(rs.getBigDecimal("preco_unitario"));
        p.setEstoqueMinimo(rs.getInt("estoque_minimo"));
        p.setAtivo(rs.getBoolean("ativo"));
        return p;
    }

    public boolean existePorNome(String nome, int idIgnorado) {
        String sql = "SELECT COUNT(*) FROM produto WHERE nome = ? AND id_produto<> ?";
        try(Connection con = ConexaoFactory.getConexao();
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, nome);
            ps.setInt(2, idIgnorado);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar nome do produto.", e);
        }
    }
}
