package br.com.cinedesk.service;

import br.com.cinedesk.dao.CategoriaDAO;
import br.com.cinedesk.dao.ProdutoDAO;
import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.model.Categoria;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.util.ValidadorUtil;

import java.math.BigDecimal;
import java.util.List;

public class ProdutoService {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private void validar(Produto p){
        if (ValidadorUtil.vazio(p.getNome())){
            throw new NegocioException("Informe o nome do produto.");
        }
        p.setNome(p.getNome().trim());

        if (p.getNome().length() > 100){
            throw new NegocioException("O nome deve ter no máximo 100 caracteres.");
        }

        if (p.getDescricao() != null && p.getDescricao().length() > 255) {
            throw new NegocioException("A descrição deve ter no máximo 255 caracteres.");
        }

        if (p.getCategoria() == null) {
            throw new NegocioException("Selecione uma categoria.");
        }

        if (p.getPrecoUnitario() == null || p.getPrecoUnitario().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("O preço deve ser maior que zero.");
        }

        if (p.getEstoqueMinimo() < 0) {
            throw new NegocioException("O estoque mínimo não pode ser negativo.");
        }

        if (produtoDAO.existePorNome(p.getNome(), p.getId())) {
            throw new NegocioException("Já existe um produto com esse nome.");
        }
    }

    public void cadastrar(Produto p){
        validar(p);
        if (p.getQuantidade() < 0){
            throw new NegocioException("A quantidade inicial não pode ser negativa.");
        }
        p.setAtivo(true);
        produtoDAO.inserir(p);
    }

    public void atualizar(Produto p){
        Produto atual = produtoDAO.buscarPorId(p.getId());
        if (atual == null){
            throw new NegocioException("Produto não encontrado.");
        }
        validar(p);
        p.setQuantidade(atual.getQuantidade());
        p.setAtivo(atual.isAtivo());
        produtoDAO.atualizar(p);
    }

    public void excluir(int id){
        produtoDAO.desativar(id);
    }

    public List<Produto> listar(){
        return produtoDAO.listar().stream().filter(Produto::isAtivo).toList();
    }

    public List<Categoria> listarCategorias(){
        return categoriaDAO.listar();
    }
}
