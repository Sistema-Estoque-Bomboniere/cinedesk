package br.com.cinedesk.view;

import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Cliente;
import br.com.cinedesk.service.ClienteService;
import br.com.cinedesk.util.FormatadorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FormCliente extends JDialog {
    private static final Color VINHO = new Color(116, 25, 25);

    private final ClienteService clienteService = new ClienteService();
    private final Cliente cliente;
    private boolean salvo = false;

    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtEmail;

    public FormCliente(Window dono, Cliente cliente) {
        super(dono, cliente == null ? "Novo Cliente" : "Editar Cliente", ModalityType.APPLICATION_MODAL);
        this.cliente = cliente;

        setLayout(new BorderLayout());
        add(criarCampos(), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        if (cliente != null) {
            preencherCampos();
        }

        pack();
        setResizable(false);
        setLocationRelativeTo(dono);
    }

    private JPanel criarCampos() {
        txtNome = new JTextField(25);
        txtCpf = new JTextField(25);
        txtTelefone = new JTextField(25);
        txtEmail = new JTextField(25);

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        p.setBorder(new EmptyBorder(15, 15, 10, 15));
        p.add(new JLabel("Nome:"));
        p.add(txtNome);
        p.add(new JLabel("CPF:"));
        p.add(txtCpf);
        p.add(new JLabel("Telefone:"));
        p.add(txtTelefone);
        p.add(new JLabel("E-mail:"));
        p.add(txtEmail);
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

    private void preencherCampos() {
        txtNome.setText(cliente.getNome());
        txtCpf.setText(FormatadorUtil.cpf(cliente.getCpf()));
        txtTelefone.setText(FormatadorUtil.telefone(cliente.getTelefone()));
        txtEmail.setText(cliente.getEmail());
    }

    private void salvar() {
        Cliente c = new Cliente();
        if (cliente != null) {
            c.setId(cliente.getId());
        }
        c.setNome(txtNome.getText());
        c.setCpf(txtCpf.getText());
        c.setTelefone(txtTelefone.getText());
        c.setEmail(txtEmail.getText());

        try {
            if (cliente == null) {
                clienteService.cadastrar(c);
            } else {
                clienteService.atualizar(c);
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
