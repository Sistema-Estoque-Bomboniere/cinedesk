package br.com.cinedesk.view;

import br.com.cinedesk.exception.NegocioException;
import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.service.AutenticacaoService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;

public class TelaCadastro extends JFrame {

    private final AutenticacaoService autenticacaoService = new AutenticacaoService();

    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtUsuario = new JTextField(20);
    private final JPasswordField txtSenha = new JPasswordField(20);
    private final JPasswordField txtConfirmarSenha = new JPasswordField(20);
    private final JButton btnCadastrar = new JButton("Cadastrar");
    private final JButton btnLogin = new JButton("Login");

    public TelaCadastro() {
        setTitle("CineDesk - Cadastro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        adicionarCampo(painel, gbc, 1, "Nome:", txtNome);
        adicionarCampo(painel, gbc, 2, "Usuário:", txtUsuario);
        adicionarCampo(painel, gbc, 3, "Senha:", txtSenha);
        adicionarCampo(painel, gbc, 4, "Confirmar senha:", txtConfirmarSenha);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        painelBotoes.add(btnCadastrar);
        painelBotoes.add(btnLogin);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painel.add(painelBotoes, gbc);

        btnCadastrar.addActionListener(e -> cadastrar());
        btnLogin.addActionListener(e -> login());


        JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cabecalho.setBackground(new Color(114, 18, 38));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        JLabel titulo = new JLabel("CineDesk - Cadastro");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        titulo.setForeground(Color.WHITE);
        cabecalho.add(titulo);

        setLayout(new BorderLayout());
        add(cabecalho, BorderLayout.NORTH);
        add(painel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int linha, String rotulo, JTextField campo) {
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.fill = GridBagConstraints.NONE;
        painel.add(new JLabel(rotulo), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        painel.add(campo, gbc);
        gbc.fill = GridBagConstraints.NONE;
    }

    private void cadastrar() {
        char[] senha = txtSenha.getPassword();
        char[] confirmacao = txtConfirmarSenha.getPassword();

        try {
            autenticacaoService.cadastrarAdministrador(txtNome.getText(), txtUsuario.getText(), senha, confirmacao);
            JOptionPane.showMessageDialog(this, "Funcionário cadastrado com sucesso! Faça o login.");
            login();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(senha, '\0');
            Arrays.fill(confirmacao, '\0');
        }
    }

    private void login() {
        new TelaLogin().setVisible(true);
        dispose();
    }
}