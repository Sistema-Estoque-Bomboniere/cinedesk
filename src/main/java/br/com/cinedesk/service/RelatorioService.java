package br.com.cinedesk.service;

import br.com.cinedesk.dao.ClienteDAO;
import br.com.cinedesk.dao.ProdutoDAO;
import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.model.Cliente;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.util.FormatadorUtil;
import br.com.cinedesk.util.Sessao;
import br.com.cinedesk.view.Tema;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import java.util.List;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class RelatorioService {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public void gerarRelatorioEstoque(File arquivo){
        verificarLogin();

        List<Produto> produtos = new ArrayList<>();
        for (Produto p : produtoDAO.listar()){
            if (p.isAtivo()){
                produtos.add(p);
            }
        }
        if (produtos.isEmpty()) {
            throw new NegocioException("Não há produtos ativos para gerar o relatório.");
        }

        try (Document doc = abrirDocumento(arquivo, false)) {
            adicionarCabecalho(doc, "Relatório de Estoque");
            PdfPTable tabela = criarTabela("Código", "Produto", "Quantidade",
                    "Estoque mínimo", "Valor em estoque", "Situação");

            int abaixoDoMinimo = 0;
            BigDecimal valorTotal = BigDecimal.ZERO;

            for (Produto p : produtos) {
                BigDecimal valor = p.getPrecoUnitario().multiply(BigDecimal.valueOf(p.getQuantidade()));
                tabela.addCell(p.getCodigo());
                tabela.addCell(p.getNome());
                tabela.addCell(String.valueOf(p.getQuantidade()));
                tabela.addCell(String.valueOf(p.getEstoqueMinimo()));
                tabela.addCell(FormatadorUtil.moeda(valor));
                tabela.addCell(p.isEstoqueCritico() ? "BAIXO" : "OK");

                if (p.isEstoqueCritico()){
                    abaixoDoMinimo++;
                }
                valorTotal = valorTotal.add(valor);
            }

            doc.add(tabela);
            Paragraph resumo = new Paragraph("Produtos abaixo do mínimo: " + abaixoDoMinimo);
            resumo.setSpacingBefore(10);
            doc.add(resumo);
            doc.add(new Paragraph("Valor total em estoque: " + FormatadorUtil.moeda(valorTotal)));
        } catch (IOException | DocumentException | ExceptionConverter e) {
            throw new NegocioException("Não foi possível salvar o PDF. Verifique se o arquivo não está aberto em outro programa.");
        }
    }

    public void gerarRelatorioProdutos(File arquivo) {
        verificarLogin();

        List<Produto> produtos = produtoDAO.listar();
        if (produtos.isEmpty()) {
            throw new NegocioException("Não há produtos cadastrados para gerar o relatório.");
        }

        try (Document doc = abrirDocumento(arquivo, true)) {
            adicionarCabecalho(doc, "Relatório de Produtos");
            PdfPTable tabela = criarTabela("Código", "Nome", "Categoria", "Preço", "Quantidade", "Status");

            int ativos = 0;
            for (Produto p : produtos) {
                tabela.addCell(p.getCodigo());
                tabela.addCell(p.getNome());
                tabela.addCell(p.getCategoria().getNome());
                tabela.addCell(FormatadorUtil.moeda(p.getPrecoUnitario()));
                tabela.addCell(String.valueOf(p.getQuantidade()));
                tabela.addCell(p.isAtivo() ? "Ativo" : "Inativo");

                if (p.isAtivo()) {
                    ativos++;
                }
            }

            doc.add(tabela);
            Paragraph resumo = new Paragraph("Total de produtos: " + produtos.size()
                    + " (" + ativos + " ativos, " + (produtos.size() - ativos) + " inativos)");
            resumo.setSpacingBefore(10);
            doc.add(resumo);
        } catch (IOException | DocumentException | ExceptionConverter e) {
            throw new NegocioException("Não foi possível salvar o PDF. Verifique se o arquivo não está aberto em outro programa.");
        }
    }

    public void gerarRelatorioClientes(File arquivo) {
        verificarLogin();

        List<Cliente> clientes = clienteDAO.listar();
        if (clientes.isEmpty()) {
            throw new NegocioException("Não há clientes cadastrados para gerar o relatório.");
        }

        try (Document doc = abrirDocumento(arquivo, true)) {
            adicionarCabecalho(doc, "Relatório de Clientes");
            PdfPTable tabela = criarTabela("Código", "Nome", "CPF", "Telefone", "E-mail", "Status");

            int ativos = 0;
            for (Cliente c : clientes) {
                tabela.addCell(c.getCodigo());
                tabela.addCell(c.getNome());
                tabela.addCell(FormatadorUtil.cpf(c.getCpf()));
                tabela.addCell(FormatadorUtil.telefone(c.getTelefone()));
                tabela.addCell(c.getEmail());
                tabela.addCell(c.isAtivo() ? "Ativo" : "Inativo");

                if (c.isAtivo()) {
                    ativos++;
                }
            }

            doc.add(tabela);
            Paragraph resumo = new Paragraph("Total de clientes: " + clientes.size()
                    + " (" + ativos + " ativos, " + (clientes.size() - ativos) + " inativos)");
            resumo.setSpacingBefore(10);
            doc.add(resumo);
        } catch (IOException | DocumentException | ExceptionConverter e) {
            throw new NegocioException("Não foi possível salvar o PDF. Verifique se o arquivo não está aberto em outro programa.");
        }
    }

    private void verificarLogin(){
        if(!Sessao.isLogado()){
            throw new NegocioException("Nenhum funcionário logado. Faça login novamente.");
        }
    }

    private Document abrirDocumento(File arquivo, boolean paisagem) throws IOException {
        Document doc = new Document(paisagem ? PageSize.A4.rotate() : PageSize.A4);
        PdfWriter.getInstance(doc, new FileOutputStream(arquivo));
        doc.open();
        return doc;
    }

    private void adicionarCabecalho(Document doc, String titulo){
        Font fonteSistema = new Font(Font.HELVETICA, 18, Font.BOLD);
        doc.add(new Paragraph("CineDesk", fonteSistema));
        Font fonteTitulo = new Font(Font.HELVETICA, 14, Font.BOLD);
        doc.add(new Paragraph(titulo, fonteTitulo));
        Font fonteInfo = new Font(Font.HELVETICA, 10, Font.NORMAL);
        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String usuario = Sessao.getFuncionarioLogado().getNome();
        Paragraph info = new Paragraph("Gerado em " + dataHora + " por " + usuario, fonteInfo);
        info.setSpacingAfter(15);
        doc.add(info);
    }

    private PdfPTable criarTabela(String... colunas){
        PdfPTable table = new PdfPTable(colunas.length);
        table.setWidthPercentage(100);
        Font fonteCabecalho = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
        for (String coluna : colunas){
            PdfPCell celula = new PdfPCell(new Phrase(coluna, fonteCabecalho));
            celula.setBackgroundColor(Tema.VINHO);
            celula.setPadding(5);
            table.addCell(celula);
        }
        table.setHeaderRows(1);
        return table;
    }
}
