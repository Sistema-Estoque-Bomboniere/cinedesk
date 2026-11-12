package br.com.cinedesk.view;

import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.MovimentacaoEstoque;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.service.MovimentacaoEstoqueService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class TelaEstoque extends JPanel {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm");

    private final MovimentacaoEstoqueService movimentacaoService = new MovimentacaoEstoqueService();

    private JTable tabela;
    private DefaultTableModel modelo;
    private List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();
    private JButton btnEditar;
    private JButton btnExcluir;
    private JTextField txtFiltro;
    private TableRowSorter<DefaultTableModel> sorter;

    public TelaEstoque() {
        setLayout(new BorderLayout(0, 8));
        add(criarBarra(), BorderLayout.NORTH);
        add(criarTabela(), BorderLayout.CENTER);
    }

    private JPanel criarBarra() {
        JButton btnNova = new JButton("Nova Movimentação");
        btnEditar = new JButton("Editar");
        btnExcluir = new JButton("Excluir");
        btnEditar.setEnabled(false);
        btnExcluir.setEnabled(false);

        btnNova.addActionListener(e -> novo());
        btnEditar.addActionListener(e -> editar());
        btnExcluir.addActionListener(e -> excluir());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNova);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);

        txtFiltro = new JTextField(20);
        txtFiltro.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        botoes.add(new JLabel("  |  Filtrar:"));
        botoes.add(txtFiltro);

        JPanel p = new JPanel(new BorderLayout());
        p.add(botoes, BorderLayout.NORTH);
        p.add(new JLabel("Duplo clique para editar. Selecione uma linha para habilitar Editar/Excluir."),
                BorderLayout.SOUTH);
        return p;
    }

    private JScrollPane criarTabela() {
        modelo = new DefaultTableModel(new String[]{"Data", "Produto", "Qtd", "Observação"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(modelo);
        tabela.setRowSorter(sorter);
        for (int i = 0; i < modelo.getColumnCount(); i++) {
            sorter.setSortable(i, false);
        }
        tabela.getTableHeader().setBackground(Tema.VINHO);
        tabela.getTableHeader().setForeground(Tema.BRANCO);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            boolean selecionou = tabela.getSelectedRow() >= 0;
            btnEditar.setEnabled(selecionou);
            btnExcluir.setEnabled(selecionou);
        });

        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    editar();
                }
            }
        });
        return new JScrollPane(tabela);
    }

    public void carregarTabela() {
        try {
            movimentacoes = movimentacaoService.listar();
            modelo.setRowCount(0);
            for (MovimentacaoEstoque m : movimentacoes) {
                modelo.addRow(new Object[]{
                        m.getDataHora().format(FORMATO_DATA),
                        m.getProduto().toString(),
                        m.getQuantidade(),
                        m.getObservacao() == null ? "" : m.getObservacao()
                });
            }
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrar() {
        String texto = txtFiltro.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }
    }

    private MovimentacaoEstoque movimentacaoSelecionada() {
        int linha = tabela.getSelectedRow();
        return movimentacoes.get(tabela.convertRowIndexToModel(linha));
    }

    private void excluir() {
        MovimentacaoEstoque m = movimentacaoSelecionada();
        String mensagem = "Excluir a movimentação de " + m.getQuantidade() + " unidade(s) de " + m.getProduto() + "?"
                + "\nO estoque do produto será reduzido nessa quantidade.";

        //confirmação com o botão sim/não (RNF06)
        Object[] opcoes = {"Sim", "Não"};
        int resposta = JOptionPane.showOptionDialog(this, mensagem, "CineDesk", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            movimentacaoService.excluir(m);
            carregarTabela();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void novo() {
        abrirFormulario(null);
    }

    private void editar() {
        abrirFormulario(movimentacaoSelecionada());
    }

    private void abrirFormulario(MovimentacaoEstoque movimentacao) {
        List<Produto> produtos;
        try {
            produtos = movimentacaoService.listarProdutosAtivos();
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (produtos.isEmpty() && movimentacao == null) {
            JOptionPane.showMessageDialog(this, "Cadastre um produto antes de registrar uma movimentação.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FormMovimentacao form = new FormMovimentacao(SwingUtilities.getWindowAncestor(this), produtos, movimentacao);
        form.setVisible(true);
        if (form.isSalvo()) {
            carregarTabela();
        }
    }
}
