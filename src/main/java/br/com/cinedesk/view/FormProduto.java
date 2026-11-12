package br.com.cinedesk.view;

import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Categoria;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.service.ProdutoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

public class FormProduto extends JDialog {
    private static final Color VINHO = new Color(116, 25, 25);

    private final ProdutoService produtoService = new ProdutoService();
    private final Produto produto;
    private boolean salvo = false;

    private JTextField txtNome;
    private JTextField txtDescricao;
    private JComboBox<Categoria> cbCategoria;
    private JSpinner spnQuantidade;
    private JTextField txtPreco;
    private JSpinner spnEstoqueMinimo;

    public FormProduto(Window dono, Produto produto) {
        super(dono, produto == null ? "Novo Produto" : "Editar Produto", ModalityType.APPLICATION_MODAL);
        this.produto = produto;

        setLayout(new BorderLayout());
        add(criarCampos(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        carregarCategorias();
        if (produto != null) {
            preencherCampos();
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private JPanel criarCampos() {
        txtNome = new JTextField(25);
        txtDescricao = new JTextField(25);
        cbCategoria = new JComboBox<>();
        spnQuantidade = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
        txtPreco = new JTextField();
        spnEstoqueMinimo = new JSpinner(new SpinnerNumberModel(10, 0, 100000, 1));

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(new EmptyBorder(15, 15, 10, 15));
        p.add(new JLabel("Nome:"));
        p.add(txtNome);
        p.add(new JLabel("Descrição:"));
        p.add(txtDescricao);
        p.add(new JLabel("Categoria:"));
        p.add(cbCategoria);
        p.add(new JLabel("Quantidade inicial:"));
        p.add(spnQuantidade);
        p.add(new JLabel("Preço unitário (R$):"));
        p.add(txtPreco);
        p.add(new JLabel("Estoque mínimo:"));
        p.add(spnEstoqueMinimo);
        return p;
    }

    private JPanel criarBotoes() {
        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.setBackground(VINHO);
        btnSalvar.setForeground(Color.WHITE);
        JButton btnCancelar = new JButton("Cancelar");

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(btnCancelar);
        p.add(btnSalvar);
        getRootPane().setDefaultButton(btnSalvar);
        return p;
    }

    private void carregarCategorias() {
        try {
            for (Categoria c : produtoService.listarCategorias()) {
                cbCategoria.addItem(c);
            }
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void preencherCampos() {
        txtNome.setText(produto.getNome());
        txtDescricao.setText(produto.getDescricao());
        cbCategoria.setSelectedItem(produto.getCategoria());
        spnQuantidade.setValue(produto.getQuantidade());
        spnQuantidade.setEnabled(false);
        txtPreco.setText(produto.getPrecoUnitario().toPlainString().replace(".", ","));
        spnEstoqueMinimo.setValue(produto.getEstoqueMinimo());
    }

    private void salvar() {
        Produto p = new Produto();
        if (produto != null) {
            p.setId(produto.getId());
        }
        p.setNome(txtNome.getText());
        p.setDescricao(txtDescricao.getText().trim());
        p.setCategoria((Categoria) cbCategoria.getSelectedItem());
        p.setQuantidade((Integer) spnQuantidade.getValue());
        p.setEstoqueMinimo((Integer) spnEstoqueMinimo.getValue());

        try {
            p.setPrecoUnitario(new BigDecimal(txtPreco.getText().trim().replace(",", ".")));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um preço válido. Ex.: 12,50", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (produto == null) {
                produtoService.cadastrar(p);
            } else {
                produtoService.atualizar(p);
            }
            salvo = true;
            dispose();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSalvo() {
        return salvo;
    }
}