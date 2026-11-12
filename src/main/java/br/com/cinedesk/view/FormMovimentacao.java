package br.com.cinedesk.view;

import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.MovimentacaoEstoque;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.service.MovimentacaoEstoqueService;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.util.List;

//janela sobreposta ao TelaEstoque para registrar (ou editar) uma nova movimentação de estoque
public class FormMovimentacao extends JDialog {

    private final MovimentacaoEstoqueService movimentacaoService = new MovimentacaoEstoqueService();
    private final MovimentacaoEstoque movimentacao;
    private boolean salvo = false;

    private JComboBox<Produto> cbProduto;
    private JSpinner spnQuantidade;
    private JTextField txtObservacao;

    public FormMovimentacao(Window dono, List<Produto> produtos, MovimentacaoEstoque movimentacao) {
        super(dono, movimentacao == null ? "Nova Movimentação" : "Editar Movimentação", ModalityType.APPLICATION_MODAL);
        this.movimentacao = movimentacao;

        setLayout(new BorderLayout());
        add(criarCampos(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        for (Produto p : produtos) {
            cbProduto.addItem(p);
        }
        if (movimentacao != null) {
            preencherCampos();
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private JPanel criarCampos() {
        cbProduto = new JComboBox<>();
        spnQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
        txtObservacao = new JTextField(25);

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(Tema.bordaFormulario());
        p.add(new JLabel("Produto:"));
        p.add(cbProduto);
        p.add(new JLabel("Quantidade:"));
        p.add(spnQuantidade);
        p.add(new JLabel("Observação:"));
        p.add(txtObservacao);
        return p;
    }

    private JPanel criarBotoes() {
        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.setBackground(Tema.VINHO);
        btnSalvar.setForeground(Tema.BRANCO);
        JButton btnCancelar = new JButton("Cancelar");

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(btnCancelar);
        p.add(btnSalvar);
        getRootPane().setDefaultButton(btnSalvar);
        return p;
    }

    private void preencherCampos() {
        if (((DefaultComboBoxModel<Produto>) cbProduto.getModel()).getIndexOf(movimentacao.getProduto()) < 0) {
            cbProduto.addItem(movimentacao.getProduto());
        }
        cbProduto.setSelectedItem(movimentacao.getProduto());
        spnQuantidade.setValue(movimentacao.getQuantidade());
        txtObservacao.setText(movimentacao.getObservacao());
    }

    private void salvar() {
        //confirma o número digitado no spinner (caso a pessoa que ta salvando tenha apertado enter direto)
        try {
            spnQuantidade.commitEdit();
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "Informe uma quantidade válida. Ex.: 10", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MovimentacaoEstoque m = new MovimentacaoEstoque();
        m.setProduto((Produto) cbProduto.getSelectedItem());
        m.setQuantidade((Integer) spnQuantidade.getValue());
        m.setObservacao(txtObservacao.getText());

        try {
            if (movimentacao == null) {
                movimentacaoService.registrarEntrada(m);
            } else {
                movimentacaoService.atualizar(movimentacao, m);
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

