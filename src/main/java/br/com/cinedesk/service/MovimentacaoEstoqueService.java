package br.com.cinedesk.service;

import br.com.cinedesk.dao.MovimentacaoEstoqueDAO;
import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.model.MovimentacaoEstoque;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.util.Sessao;
import br.com.cinedesk.util.ValidadorUtil;

import java.time.LocalDateTime;
import java.util.List;

public class MovimentacaoEstoqueService {
    private static final int TAMANHO_MAXIMO_OBSERVACAO = 255;

    private final MovimentacaoEstoqueDAO movimentacaoDAO = new MovimentacaoEstoqueDAO();

    private void validar(MovimentacaoEstoque m) {
        if (m.getProduto() == null) {
            throw new NegocioException("Selecione um produto.");
        }

        if (m.getQuantidade() <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }

        if (ValidadorUtil.vazio(m.getObservacao())) {
            m.setObservacao(null);
        } else {
            m.setObservacao(m.getObservacao().trim());
            if (m.getObservacao().length() > TAMANHO_MAXIMO_OBSERVACAO) {
                throw new NegocioException("A observação deve ter no máximo " + TAMANHO_MAXIMO_OBSERVACAO + " caracteres.");
            }
        }
    }

    public void registrarEntrada(MovimentacaoEstoque m) {
        verificarLogin();
        validar(m);
        m.setFuncionario(Sessao.getFuncionarioLogado());
        m.setDataHora(LocalDateTime.now());
        movimentacaoDAO.inserir(m);
    }

    // "original" é a movimentação como está no banco; "m" traz os dados novos digitados
    public void atualizar(MovimentacaoEstoque original, MovimentacaoEstoque m) {
        verificarLogin();
        validar(m);

        // Desfazer a quantidade antiga não pode deixar o estoque negativo
        if (original.getProduto().getId() == m.getProduto().getId()) {
            int diferenca = m.getQuantidade() - original.getQuantidade();
            if (diferenca < 0) {
                verificarEstoque(original.getProduto().getId(), -diferenca,
                        "Não é possível diminuir esta entrada");
            }
        } else {
            verificarEstoque(original.getProduto().getId(), original.getQuantidade(),
                    "Não é possível trocar o produto desta entrada");
        }

        m.setId(original.getId());
        movimentacaoDAO.atualizar(m);
    }

    public void excluir(MovimentacaoEstoque m) {
        verificarLogin();
        verificarEstoque(m.getProduto().getId(), m.getQuantidade(), "Não é possível excluir esta entrada");
        movimentacaoDAO.excluir(m.getId());
    }

    public List<MovimentacaoEstoque> listar() {
        return movimentacaoDAO.listar();
    }

    public List<Produto> listarProdutosAtivos() {
        return movimentacaoDAO.listarProdutosAtivos();
    }

    // Confere se o produto ainda tem a quantidade que vai ser retirada do estoque
    private void verificarEstoque(int produtoId, int quantidadeRetirada, String acao) {
        Produto produto = movimentacaoDAO.buscarEstoqueProduto(produtoId);
        if (produto == null) {
            throw new NegocioException("Produto não encontrado.");
        }

        if (produto.getQuantidade() < quantidadeRetirada) {
            throw new NegocioException(acao + ": o produto " + produto + " tem apenas "
                    + produto.getQuantidade() + " unidade(s) em estoque.");
        }
    }

    private void verificarLogin(){
        if(!Sessao.isLogado()){
            throw new NegocioException("Nenhum funcionário logado. Faça login novamente.");
        }
    }
}
