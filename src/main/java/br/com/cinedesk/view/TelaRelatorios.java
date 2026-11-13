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

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(btnEstoque);
        return p;
    }

    private void gerarEstoque() {
        File arquivo = escolherArquivo("relatorio-estoque");
        if (arquivo == null) {
            return;  // usuário cancelou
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