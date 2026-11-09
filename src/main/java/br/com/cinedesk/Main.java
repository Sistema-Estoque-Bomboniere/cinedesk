package br.com.cinedesk;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.service.AutenticacaoService;
import br.com.cinedesk.view.TelaCadastro;
import br.com.cinedesk.view.TelaLogin;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                AutenticacaoService autenticacaoService = new AutenticacaoService();

                if (autenticacaoService.precisaCadastrarAdmin()) {
                    new TelaCadastro().setVisible(true);
                } else {
                    new TelaLogin().setVisible(true);
                }
            } catch (PersistenciaException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}