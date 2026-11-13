package br.com.cinedesk.view;

import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.service.RelatorioService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class TelaRelatorios extends JPanel {
    private final RelatorioService relatorioService = new RelatorioService();

    public TelaRelatorios() {
        setLayout(new BorderLayout(0, 8));
        add(new JLabel("Escolha o relatório que deseja gerar em PDF."), BorderLayout.NORTH);
        add(criarBotoes(), BorderLayout.CENTER);
    }

    private JPanel criarBotoes() {
        JButton btnEstoque = new JButton("Relatório de Estoque");
        btnEstoque.addActionListener(e -> gerarEstoque());

        JButton btnProdutos = new JButton("Relatório de Produtos");
        btnProdutos.addActionListener(e -> gerarProdutos());

        JButton btnClientes = new JButton("Relatório de Clientes");
        btnClientes.addActionListener(e -> gerarClientes());

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(btnEstoque);
        p.add(btnProdutos);
        p.add(btnClientes);
        return p;
    }

    private void gerarEstoque() {
        File arquivo = escolherArquivo("relatorio-estoque");
        if (arquivo == null) {
            return;
        }
        try {
            relatorioService.gerarRelatorioEstoque(arquivo);
            perguntarSeAbre(arquivo);
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gerarProdutos() {
        File arquivo = escolherArquivo("relatorio-produtos");
        if (arquivo == null) {
            return;
        }
        try {
            relatorioService.gerarRelatorioProdutos(arquivo);
            perguntarSeAbre(arquivo);
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gerarClientes() {
        File arquivo = escolherArquivo("relatorio-clientes");
        if (arquivo == null) {
            return;
        }
        try {
            relatorioService.gerarRelatorioClientes(arquivo);
            perguntarSeAbre(arquivo);
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File escolherArquivo(String nomeBase) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivo PDF", "pdf"));
        chooser.setSelectedFile(new File(nomeBase + "-" + LocalDate.now() + ".pdf"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION){
            return null;
        }
        File arquivo = chooser.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".pdf")){
            arquivo =  new File(arquivo.getParentFile(), arquivo.getName() + ".pdf");
        }
        if (arquivo.exists()){
            int resposta = JOptionPane.showConfirmDialog(this,
                    "O arquivo já existe. Deseja substituir?", "CineDesk", JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return arquivo;
    }
    private void perguntarSeAbre(File arquivo) {
        int resposta = JOptionPane.showConfirmDialog(this,
                "Relatório gerado com sucesso!\nDeseja abrir o arquivo?", "CineDesk", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            try {
                Desktop.getDesktop().open(arquivo);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Não foi possível abrir o PDF. Abra o arquivo manualmente.",
                        "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}