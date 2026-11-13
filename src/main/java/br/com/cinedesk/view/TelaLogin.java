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

public class TelaLogin extends JFrame{

    private final JTextField txtUsuario = new JTextField(20);
    private final JPasswordField txtSenha = new JPasswordField(20);
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnCadastrar = new JButton("Cadastrar");
    private final AutenticacaoService autenticacaoService = new AutenticacaoService();

    public TelaLogin() {
        setTitle("CineDesk - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        adicionarCampo(painel, gbc, 0, "Usuário:", txtUsuario);
        adicionarCampo(painel, gbc, 1, "Senha:", txtSenha);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        painelBotoes.add(btnLogin);
        painelBotoes.add(btnCadastrar);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painel.add(painelBotoes, gbc);

        btnLogin.addActionListener(e -> login());
        btnCadastrar.addActionListener(e -> abrirCadastro());


        getRootPane().setDefaultButton(btnLogin);


        JPanel cabecalho = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        cabecalho.setBackground(new Color(114, 18, 38));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        JLabel titulo = new JLabel("CineDesk - Login");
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

    private void abrirCadastro() {
        new TelaCadastro().setVisible(true);
        dispose();
    }

    private void login() {
        char[] senha = txtSenha.getPassword();

        try {
            autenticacaoService.autenticar(txtUsuario.getText(), senha);
            new TelaInicio().setVisible(true);
            dispose();
        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            txtSenha.setText("");
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(senha, '\0');
        }
    }
}