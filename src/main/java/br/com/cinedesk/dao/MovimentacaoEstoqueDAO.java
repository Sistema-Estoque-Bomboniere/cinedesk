// TODO: uncomment when the MovimentacaoEstoque model is ready
// package br.com.cinedesk.dao;
//
// import br.com.cinedesk.model.Funcionario;
// import br.com.cinedesk.model.MovimentacaoEstoque;
// import br.com.cinedesk.model.Produto;
// import br.com.cinedesk.util.ConexaoFactory;
//
// import java.sql.*;
// import java.util.ArrayList;
// import java.util.List;
//
// public class MovimentacaoEstoqueDAO {
//
//     private static final String SELECT_BASE =
//             "SELECT m.id, m.tipo, m.quantidade, m.data_hora, m.observacao, " +
//                     "p.id AS produto_id, p.nome AS produto_nome, " +
//                     "f.id AS funcionario_id, f.nome AS funcionario_nome " +
//                     "FROM movimentacao_estoque m " +
//                     "JOIN produto p ON p.id = m.produto_id " +
//                     "JOIN funcionario f ON f.id = m.funcionario_id ";
//
//     /**
//      * Registra a movimentação E atualiza a quantidade do produto, tudo na mesma
//      * transação: ou grava os dois, ou não grava nenhum.
//      * Em uma SAIDA, lança SQLException se não houver estoque suficiente.
//      */
//     public void inserir(MovimentacaoEstoque m) throws SQLException {
//         String sqlMov = "INSERT INTO movimentacao_estoque " +
//                 "(produto_id, funcionario_id, tipo, quantidade, data_hora, observacao) " +
//                 "VALUES (?, ?, ?, ?, ?, ?)";
//
//         boolean entrada = "ENTRADA".equalsIgnoreCase(m.getTipo());
//         String sqlEstoque = entrada
//                 ? "UPDATE produto SET quantidade = quantidade + ? WHERE id = ?"
//                 : "UPDATE produto SET quantidade = quantidade - ? WHERE id = ? AND quantidade >= ?";
//
//         try (Connection con = ConexaoFactory.getConexao()) {
//             con.setAutoCommit(false);
//             try {
//                 // 1) atualiza o estoque do produto
//                 try (PreparedStatement ps = con.prepareStatement(sqlEstoque)) {
//                     ps.setInt(1, m.getQuantidade());
//                     ps.setInt(2, m.getProduto().getId());
//                     if (!entrada) ps.setInt(3, m.getQuantidade());
//                     if (ps.executeUpdate() == 0) {
//                         throw new SQLException("Estoque insuficiente ou produto inexistente.");
//                     }
//                 }
//                 // 2) grava o histórico
//                 try (PreparedStatement ps = con.prepareStatement(sqlMov, Statement.RETURN_GENERATED_KEYS)) {
//                     ps.setInt(1, m.getProduto().getId());
//                     ps.setInt(2, m.getFuncionario().getId());
//                     ps.setString(3, m.getTipo().toUpperCase());
//                     ps.setInt(4, m.getQuantidade());
//                     ps.setTimestamp(5, Timestamp.valueOf(m.getDataHora()));
//                     ps.setString(6, m.getObservacao());
//                     ps.executeUpdate();
//                     try (ResultSet rs = ps.getGeneratedKeys()) {
//                         if (rs.next()) m.setId(rs.getInt(1));
//                     }
//                 }
//                 con.commit();
//             } catch (SQLException e) {
//                 con.rollback();
//                 throw e;
//             } finally {
//                 con.setAutoCommit(true);
//             }
//         }
//     }
//
//     public List<MovimentacaoEstoque> listar() throws SQLException {
//         List<MovimentacaoEstoque> lista = new ArrayList<>();
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY m.data_hora DESC");
//              ResultSet rs = ps.executeQuery()) {
//             while (rs.next()) lista.add(mapear(rs));
//         }
//         return lista;
//     }
//
//     public List<MovimentacaoEstoque> listarPorProduto(int produtoId) throws SQLException {
//         List<MovimentacaoEstoque> lista = new ArrayList<>();
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(
//                      SELECT_BASE + "WHERE m.produto_id = ? ORDER BY m.data_hora DESC")) {
//             ps.setInt(1, produtoId);
//             try (ResultSet rs = ps.executeQuery()) {
//                 while (rs.next()) lista.add(mapear(rs));
//             }
//         }
//         return lista;
//     }
//
//     public MovimentacaoEstoque buscarPorId(int id) throws SQLException {
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE m.id = ?")) {
//             ps.setInt(1, id);
//             try (ResultSet rs = ps.executeQuery()) {
//                 if (rs.next()) return mapear(rs);
//             }
//         }
//         return null;
//     }
//
//     private MovimentacaoEstoque mapear(ResultSet rs) throws SQLException {
//         Produto p = new Produto();
//         p.setId(rs.getInt("produto_id"));
//         p.setNome(rs.getString("produto_nome"));
//
//         Funcionario f = new Funcionario();
//         f.setId(rs.getInt("funcionario_id"));
//         f.setNome(rs.getString("funcionario_nome"));
//
//         MovimentacaoEstoque m = new MovimentacaoEstoque();
//         m.setId(rs.getInt("id"));
//         m.setProduto(p);
//         m.setFuncionario(f);
//         m.setTipo(rs.getString("tipo"));
//         m.setQuantidade(rs.getInt("quantidade"));
//         m.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
//         m.setObservacao(rs.getString("observacao"));
//         return m;
//     }
// }