package br.com.cinedesk.view;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.service.ProdutoService;
import br.com.cinedesk.util.FormatadorUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;

public class TelaProduto extends JPanel {
    private static final Color VINHO = new Color(116, 25, 25);

    private final ProdutoService produtoService = new ProdutoService();

    private JTable tabela;
    private DefaultTableModel modelo;
    private List<Produto> produtos;
    private JButton btnEditar;
    private JButton btnExcluir;
    private JTextField txtFiltro;
    private TableRowSorter<DefaultTableModel> sorter;



    public TelaProduto() {
        setLayout(new BorderLayout(0, 8));
        add(criarBarra(), BorderLayout.NORTH);
        add(criarTabela(), BorderLayout.CENTER);
    }

    private JPanel criarBarra() {
        JButton btnNovo = new JButton("Novo");
        btnEditar = new JButton("Editar");
        btnExcluir = new JButton("Excluir");
        btnEditar.setEnabled(false);
        btnExcluir.setEnabled(false);

        btnNovo.addActionListener(e -> novo());
        btnEditar.addActionListener(e -> editar());
        btnExcluir.addActionListener(e -> excluir());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNovo);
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
        modelo = new DefaultTableModel(
                new String[]{"Código", "Produto", "Categoria", "Quantidade", "Preço Unitário", "Estoque Mínimo", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(modelo);
        tabela.setRowSorter(sorter);
        tabela.getTableHeader().setBackground(VINHO);
        tabela.getTableHeader().setForeground(Color.WHITE);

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
            produtos = produtoService.listar();
            modelo.setRowCount(0);
            for (Produto p : produtos) {
                modelo.addRow(new Object[]{
                        p.getCodigo(),
                        p.getNome(),
                        p.getCategoria().getNome(),
                        p.getQuantidade(),
                        FormatadorUtil.decimal(p.getPrecoUnitario()),
                        p.getEstoqueMinimo(),
                        p.isEstoqueCritico() ? "Crítico" : "Normal"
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

    private Produto produtoSelecionado() {
        int linha = tabela.getSelectedRow();
        return produtos.get(tabela.convertRowIndexToModel(linha));
    }

    private void excluir() {
        Produto p = produtoSelecionado();
        int resposta = JOptionPane.showConfirmDialog(this,
                "Excluir o produto " + p + "?", "CineDesk", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            produtoService.excluir(p.getId());
            carregarTabela();
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void novo() {
        abrirFormulario(null);
    }

    private void editar() {
        abrirFormulario(produtoSelecionado());
    }

    private void abrirFormulario(Produto produto){
        FormProduto form = new FormProduto(SwingUtilities.getWindowAncestor(this), produto);
        form.setVisible(true);
        if (form.isSalvo()){
            carregarTabela();
        }
    }
}