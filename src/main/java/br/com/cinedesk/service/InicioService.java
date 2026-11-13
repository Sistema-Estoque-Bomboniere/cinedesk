package br.com.cinedesk.service;

import br.com.cinedesk.dao.ClienteDAO;
import br.com.cinedesk.dao.MovimentacaoEstoqueDAO;
import br.com.cinedesk.dao.ProdutoDAO;
import br.com.cinedesk.model.Cliente;
import br.com.cinedesk.model.MovimentacaoEstoque;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.model.ResumoInicio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InicioService {
    private static final int DIAS_ENTRADAS_RECENTES = 7;

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final MovimentacaoEstoqueDAO movimentacaoEstoqueDAO = new MovimentacaoEstoqueDAO();

    public ResumoInicio carregarResumo(){
        List<Produto> produtos = listarProdutosAtivos();

        int estoqueBaixo = 0;

        for (Produto p: produtos){
            if (p.isEstoqueCritico()){
                estoqueBaixo++;
            }
        }

        LocalDateTime limite = LocalDateTime.now().minusDays(DIAS_ENTRADAS_RECENTES);

        int entradasRecentes = 0;

        for (MovimentacaoEstoque m : movimentacaoEstoqueDAO.listar()){
            if (m.getDataHora().isAfter(limite)){
                entradasRecentes++;
            }
        }

        int clientesAtivos = 0;

        for (Cliente c : clienteDAO.listar()){
            if (c.isAtivo()){
                clientesAtivos++;
            }
        }

        return new ResumoInicio(produtos.size(), estoqueBaixo, entradasRecentes, clientesAtivos);
    }

    public List<Produto> listarProdutosAtivos() {
        List<Produto> ativos = new ArrayList<>();
        for (Produto p : produtoDAO.listar()){
            if (p.isAtivo()){
                ativos.add(p);
            }
        }
        return ativos;
    }
}
