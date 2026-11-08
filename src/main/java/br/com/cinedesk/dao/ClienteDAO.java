// TODO: uncomment when the Cliente model is ready
// package br.com.cinedesk.dao;
//
// import br.com.cinedesk.model.Cliente;
// import br.com.cinedesk.util.ConexaoFactory;
//
// import java.sql.*;
// import java.util.ArrayList;
// import java.util.List;
//
// public class ClienteDAO {
//     private static final String SELECT_BASE = "SELECT id, nome, cpf, telefone, email, ativo FROM cliente ";
//
//     public void inserir(Cliente c) throws SQLException {
//         String sql = "INSERT INTO cliente (nome, cpf, telefone, email, ativo) VALUES (?, ?, ?, ?, ?)";
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
//             preencher(ps, c);
//             ps.executeUpdate();
//             try (ResultSet rs = ps.getGeneratedKeys()) {
//                 if (rs.next()) c.setId(rs.getInt(1));
//             }
//         }
//     }
//
//     public List<Cliente> listar() throws SQLException {
//         List<Cliente> lista = new ArrayList<>();
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(SELECT_BASE + "ORDER BY nome");
//              ResultSet rs = ps.executeQuery()) {
//             while (rs.next()) lista.add(mapear(rs));
//         }
//         return lista;
//     }
//
//     public Cliente buscarPorId(int id) throws SQLException {
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(SELECT_BASE + "WHERE id = ?")) {
//             ps.setInt(1, id);
//             try (ResultSet rs = ps.executeQuery()) {
//                 if (rs.next()) return mapear(rs);
//             }
//         }
//         return null;
//     }
//
//     public void atualizar(Cliente c) throws SQLException {
//         String sql = "UPDATE cliente SET nome = ?, cpf = ?, telefone = ?, email = ?, ativo = ? WHERE id = ?";
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(sql)) {
//             preencher(ps, c);
//             ps.setInt(6, c.getId());
//             ps.executeUpdate();
//         }
//     }
//
//     public void excluir(int id) throws SQLException {
//         String sql = "DELETE FROM cliente WHERE id = ?";
//         try (Connection con = ConexaoFactory.getConexao();
//              PreparedStatement ps = con.prepareStatement(sql)) {
//             ps.setInt(1, id);
//             ps.executeUpdate();
//         }
//     }
//
//     // Parâmetros 1 a 5, na mesma ordem do INSERT e do UPDATE
//     private void preencher(PreparedStatement ps, Cliente c) throws SQLException {
//         ps.setString(1, c.getNome());
//         ps.setString(2, c.getCpf());
//         ps.setString(3, c.getTelefone());
//         ps.setString(4, c.getEmail());
//         ps.setBoolean(5, c.isAtivo());
//     }
//
//     private Cliente mapear(ResultSet rs) throws SQLException {
//         Cliente c = new Cliente();
//         c.setId(rs.getInt("id"));
//         c.setNome(rs.getString("nome"));
//         c.setCpf(rs.getString("cpf"));
//         c.setTelefone(rs.getString("telefone"));
//         c.setEmail(rs.getString("email"));
//         c.setAtivo(rs.getBoolean("ativo"));
//         return c;
//     }
// }