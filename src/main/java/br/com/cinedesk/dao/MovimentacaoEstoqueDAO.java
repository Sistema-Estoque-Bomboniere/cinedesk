package br.com.cinedesk.dao;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Funcionario;
import br.com.cinedesk.model.MovimentacaoEstoque;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.util.ConexaoFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Alinhado com o script database/cinedesk.sql: a tabela movimentacao_estoque
// não tem coluna "tipo", então toda movimentação é uma ENTRADA (RF11).
public class MovimentacaoEstoqueDAO {

    private static final String SELECT_BASE =
            "SELECT m.id_movimentacao, m.quantidade, m.data_hora_movimentacao, m.observacao, " +
                    "p.id_produto AS produto_id, p.nome AS produto_nome, " +
                    "f.id_funcionario AS funcionario_id, f.nome AS funcionario_nome " +
                    "FROM movimentacao_estoque m " +
                    "JOIN produto p ON p.id_produto = m.id_produto " +
                    "JOIN funcionario f ON f.id_funcionario = m.id_funcionario ";

    /**
     * Registra a movimentação E soma a quantidade no produto, tudo na mesma
     * transação: ou grava os dois, ou não grava nenhum.
     */
    public void inserir(MovimentacaoEstoque m) {
        String sqlMov = "INSERT INTO movimentacao_estoque " +
                "(id_produto, id_funcionario, quantidade, data_hora_movimentacao, observacao) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoFactory.getConexao()) {
            con.setAutoCommit(false);
            try {
                // 1) atualiza o estoque do produto
                somarEstoque(con, m.getProduto().getId(), m.getQuantidade());

                // 2) grava o histórico
                try (PreparedStatement ps = con.prepareStatement(sqlMov, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, m.getProduto().getId());
                    ps.setInt(2, m.getFuncionario().getId());
                    ps.setInt(3, m.getQuantidade());
                    ps.setTimestamp(4, Timestamp.valueOf(m.getDataHora()));
                    ps.setString(5, m.getObservacao());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) m.setId(rs.getInt(1));
                    }
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao registrar a movimentação de estoque.", e);
        }
    }

    public List<MovimentacaoEstoque> listar() {
        List<MovimentacaoEstoque> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY m.data_hora_movimentacao DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar as movimentações de estoque.", e);
        }
        return lista;
    }

    public List<MovimentacaoEstoque> listarPorProduto(int produtoId) {
        List<MovimentacaoEstoque> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(
                     SELECT_BASE + "WHERE m.id_produto = ? ORDER BY m.data_hora_movimentacao DESC")) {
            ps.setInt(1, produtoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar as movimentações do produto.", e);
        }
        return lista;
    }

    public MovimentacaoEstoque buscarPorId(int id) {
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE m.id_movimentacao = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar a movimentação de estoque.", e);
        }
        return null;
    }

    /**
     * Altera produto, quantidade e observação de uma movimentação e corrige o
     * estoque na mesma transação (desfaz a quantidade antiga e aplica a nova).
     * A data/hora e o funcionário da movimentação original são mantidos.
     */
    public void atualizar(MovimentacaoEstoque m) {
        String sql = "UPDATE movimentacao_estoque SET id_produto = ?, quantidade = ?, observacao = ? " +
                "WHERE id_movimentacao = ?";

        try (Connection con = ConexaoFactory.getConexao()) {
            con.setAutoCommit(false);
            try {
                int[] antiga = buscarProdutoEQuantidade(con, m.getId());
                int produtoAntigo = antiga[0];
                int quantidadeAntiga = antiga[1];
                int produtoNovo = m.getProduto().getId();

                // 1) corrige o estoque
                if (produtoAntigo == produtoNovo) {
                    int diferenca = m.getQuantidade() - quantidadeAntiga;
                    if (diferenca > 0) somarEstoque(con, produtoNovo, diferenca);
                    if (diferenca < 0) subtrairEstoque(con, produtoNovo, -diferenca);
                } else {
                    subtrairEstoque(con, produtoAntigo, quantidadeAntiga);
                    somarEstoque(con, produtoNovo, m.getQuantidade());
                }

                // 2) atualiza o histórico
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, produtoNovo);
                    ps.setInt(2, m.getQuantidade());
                    ps.setString(3, m.getObservacao());
                    ps.setInt(4, m.getId());
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao editar a movimentação de estoque.", e);
        }
    }

    /**
     * Exclui a movimentação e retira do produto a quantidade que ela tinha
     * somado, na mesma transação.
     */
    public void excluir(int id) {
        String sql = "DELETE FROM movimentacao_estoque WHERE id_movimentacao = ?";

        try (Connection con = ConexaoFactory.getConexao()) {
            con.setAutoCommit(false);
            try {
                int[] antiga = buscarProdutoEQuantidade(con, id);
                subtrairEstoque(con, antiga[0], antiga[1]);

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir a movimentação de estoque.", e);
        }
    }

    // Produtos ativos que podem receber uma entrada (lista do campo "Produto" da Nova Movimentação)
    public List<Produto> listarProdutosAtivos() {
        String sql = "SELECT id_produto, nome, quantidade, estoque_minimo FROM produto WHERE ativo = TRUE ORDER BY nome";
        List<Produto> lista = new ArrayList<>();
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearProduto(rs));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao carregar os produtos.", e);
        }
        return lista;
    }

    // Estoque atual de um produto, para conferir antes de editar ou excluir uma entrada
    public Produto buscarEstoqueProduto(int produtoId) {
        String sql = "SELECT id_produto, nome, quantidade, estoque_minimo FROM produto WHERE id_produto = ?";
        try (Connection con = ConexaoFactory.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, produtoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearProduto(rs);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar o estoque do produto.", e);
        }
        return null;
    }

    // Retorna {id_produto, quantidade} da movimentação, travando a linha até o fim da transação
    private int[] buscarProdutoEQuantidade(Connection con, int idMovimentacao) throws SQLException {
        String sql = "SELECT id_produto, quantidade FROM movimentacao_estoque WHERE id_movimentacao = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMovimentacao);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[]{rs.getInt("id_produto"), rs.getInt("quantidade")};
                }
            }
        }
        throw new SQLException("Movimentação inexistente.");
    }

    private void somarEstoque(Connection con, int produtoId, int quantidade) throws SQLException {
        String sql = "UPDATE produto SET quantidade = quantidade + ? WHERE id_produto = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            ps.setInt(2, produtoId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Produto inexistente.");
            }
        }
    }

    // Lança SQLException se o produto não tiver estoque suficiente
    private void subtrairEstoque(Connection con, int produtoId, int quantidade) throws SQLException {
        String sql = "UPDATE produto SET quantidade = quantidade - ? WHERE id_produto = ? AND quantidade >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantidade);
            ps.setInt(2, produtoId);
            ps.setInt(3, quantidade);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Estoque insuficiente ou produto inexistente.");
            }
        }
    }

    private Produto mapearProduto(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id_produto"));
        p.setNome(rs.getString("nome"));
        p.setQuantidade(rs.getInt("quantidade"));
        p.setEstoqueMinimo(rs.getInt("estoque_minimo"));
        return p;
    }

    private MovimentacaoEstoque mapear(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("produto_id"));
        p.setNome(rs.getString("produto_nome"));

        Funcionario f = new Funcionario();
        f.setId(rs.getInt("funcionario_id"));
        f.setNome(rs.getString("funcionario_nome"));

        MovimentacaoEstoque m = new MovimentacaoEstoque();
        m.setId(rs.getInt("id_movimentacao"));
        m.setProduto(p);
        m.setFuncionario(f);
        m.setQuantidade(rs.getInt("quantidade"));
        m.setDataHora(rs.getTimestamp("data_hora_movimentacao").toLocalDateTime());
        m.setObservacao(rs.getString("observacao"));
        return m;
    }
}
