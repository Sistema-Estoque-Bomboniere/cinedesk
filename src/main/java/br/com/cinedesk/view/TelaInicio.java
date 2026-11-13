package br.com.cinedesk.view;

import br.com.cinedesk.exception.PersistenciaException;
import br.com.cinedesk.model.Produto;
import br.com.cinedesk.model.ResumoInicio;
import br.com.cinedesk.service.InicioService;
import br.com.cinedesk.util.FormatadorUtil;
import br.com.cinedesk.util.Sessao;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class TelaInicio extends JFrame {
    /* ============ PALETA DE CORES ============ */
    private static final Color VINHO = new Color(116, 25, 25);
    private static final Color FUNDO = new Color(190, 190, 190);
    private static final Color BRANCO = Color.WHITE;
    private static final String VERSAO = "1.0.0";

    private static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONTE_BOTAO  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONTE_TEXTO  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONTE_CARD   = new Font("Segoe UI", Font.BOLD, 26);

    /* ============ ============*/

    private JTable tabela;
    private DefaultTableModel modelo;
    private JTextField txtPesquisa;
    private JComboBox<String> cbFiltro;
    private CardLayout cards;
    private JPanel painelCentral;
    private TelaProduto telaProduto;
    private TelaClientes telaClientes;
    private TelaEstoque telaEstoque;
    private TelaRelatorios telaRelatorios;
    private JButton[] botoesMenu;
    private JButton btnInicio;
    private JButton btnProdutos;
    private JButton btnClientes;
    private JButton btnEstoque;
    private JButton btnRelatorios;
    private final InicioService inicioService = new InicioService();
    private JLabel lblTotalProdutos;
    private JLabel lblEstoqueBaixo;
    private JLabel lblEntradasRecentes;
    private JLabel lblTotalClientes;
    private TableRowSorter<DefaultTableModel> sorter;

    public TelaInicio(){
        setTitle("CineDesk - Controle de Estoque da Bomboniere");
        setSize(1100,650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setJMenuBar(criarMenu());
        add(criarMenuLateral(), BorderLayout.WEST);
        add(criarPainelCentral(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
        atualizarInicio();

    }

    private JMenuBar criarMenu() {
        JMenu menuSistema = new JMenu("Sistema");
        JMenuItem itemVersao = new JMenuItem("Versão do sistema");
        itemVersao.addActionListener(e -> mostrarVersao());
        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.addActionListener(e -> sair());
        menuSistema.add(itemVersao);
        menuSistema.addSeparator();
        menuSistema.add(itemSair);

        JMenu menuCadastros = new JMenu("Cadastros");
        JMenuItem itemProdutos = new JMenuItem("Produtos");
        itemProdutos.addActionListener(e -> btnProdutos.doClick());
        JMenuItem itemClientes = new JMenuItem("Clientes");
        itemClientes.addActionListener(e -> btnClientes.doClick());
        menuCadastros.add(itemProdutos);
        menuCadastros.add(itemClientes);

        JMenu menuEstoque = new JMenu("Estoque");
        JMenuItem itemMovimentacoes = new JMenuItem("Movimentações");
        itemMovimentacoes.addActionListener(e -> btnEstoque.doClick());
        menuEstoque.add(itemMovimentacoes);

        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem itemRelEstoque = new JMenuItem("Relatório de Estoque");
        itemRelEstoque.addActionListener(e -> telaRelatorios.gerarEstoque());
        JMenuItem itemRelProdutos = new JMenuItem("Relatório de Produtos");
        itemRelProdutos.addActionListener(e -> telaRelatorios.gerarProdutos());
        JMenuItem itemRelClientes = new JMenuItem("Relatório de Clientes");
        itemRelClientes.addActionListener(e -> telaRelatorios.gerarClientes());
        menuRelatorios.add(itemRelEstoque);
        menuRelatorios.add(itemRelProdutos);
        menuRelatorios.add(itemRelClientes);

        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem itemComoUsar = new JMenuItem("Como usar o CineDesk");
        itemComoUsar.addActionListener(e -> mostrarAjuda());
        menuAjuda.add(itemComoUsar);

        JMenuBar bar = new JMenuBar();
        bar.add(menuSistema);
        bar.add(menuCadastros);
        bar.add(menuEstoque);
        bar.add(menuRelatorios);
        bar.add(menuAjuda);
        return bar;
    }

    private void mostrarVersao() {
        JOptionPane.showMessageDialog(this,
                "<html><b>CineDesk</b> - versão " + VERSAO + "<br>"
                        + "Controle de Estoque da Bomboniere<br><br>"
                        + "Equipe 03 - Etec Uirapuru, 2026</html>",
                "Versão do sistema", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarAjuda() {
        JOptionPane.showMessageDialog(this,
                "<html><b>Início:</b> resumo do sistema e produtos em estoque.<br>"
                        + "<b>Produtos:</b> cadastrar, editar e excluir produtos.<br>"
                        + "<b>Clientes:</b> cadastrar, editar e excluir clientes.<br>"
                        + "<b>Estoque:</b> registrar as entradas de produtos.<br>"
                        + "<b>Relatórios:</b> gerar os relatórios em PDF.</html>",
                "Como usar o CineDesk", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel criarMenuLateral(){
        JPanel p = new JPanel(new BorderLayout());
        p.setPreferredSize(new Dimension(150,0));
        p.setBackground(Color.WHITE);

        JPanel topo = new JPanel(new GridLayout(0,1,0,8));
        topo.setOpaque(false);
        btnInicio = new JButton("Início");
        btnProdutos = new JButton("Produtos");
        btnClientes = new JButton("Clientes");
        btnEstoque = new JButton("Estoque");
        btnRelatorios = new JButton("Relatórios");
        botoesMenu = new JButton[]{btnInicio, btnProdutos, btnClientes, btnEstoque, btnRelatorios};
        selecionarMenu(btnInicio);

        btnInicio.addActionListener(e -> {
            atualizarInicio();
            selecionarMenu(btnInicio);
            cards.show(painelCentral, "inicio");
        });
        topo.add(btnInicio);
        btnProdutos.addActionListener(e -> {
            telaProduto.carregarTabela();
            selecionarMenu(btnProdutos);
            cards.show(painelCentral, "produtos");
        });
        topo.add(btnProdutos);
        btnClientes.addActionListener(e -> {
            telaClientes.carregarTabela();
            selecionarMenu(btnClientes);
            cards.show(painelCentral, "clientes");
        });
        topo.add(btnClientes);
        btnEstoque.addActionListener(e -> {
            telaEstoque.carregarTabela();
            selecionarMenu(btnEstoque);
            cards.show(painelCentral, "estoque");
        });
        topo.add(btnEstoque);
        btnRelatorios.addActionListener(e -> {
            selecionarMenu(btnRelatorios);
            cards.show(painelCentral, "relatorios");
        });
        topo.add(btnRelatorios);
        p.add(topo, BorderLayout.NORTH);
        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> sair());
        p.add(btnSair, BorderLayout.SOUTH);
        return p;
    }

    private void selecionarMenu(JButton selecionado) {
        for (JButton b : botoesMenu) {
            boolean ativo = b == selecionado;
            b.setBackground(ativo ? VINHO : UIManager.getColor("Button.background"));
            b.setForeground(ativo ? Color.WHITE : UIManager.getColor("Button.foreground"));
        }
    }

    private void sair() {
        int resposta = JOptionPane.showConfirmDialog(this, "Deseja sair do sistema?", "Sair", JOptionPane.YES_NO_OPTION);

        if (resposta == JOptionPane.YES_OPTION) {
            Sessao.encerrar();
            new TelaLogin().setVisible(true);
            dispose();
        }
    }

    private JPanel criarPainelCentral() {
        cards = new CardLayout();
        painelCentral = new JPanel(cards);
        telaProduto = new TelaProduto();
        painelCentral.add(criarCentro(), "inicio");
        telaClientes = new TelaClientes();
        painelCentral.add(telaProduto, "produtos");
        painelCentral.add(telaClientes, "clientes");
        telaEstoque = new TelaEstoque();
        painelCentral.add(telaEstoque, "estoque");
        telaRelatorios = new TelaRelatorios();
        painelCentral.add(telaRelatorios, "relatorios");

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.add(criarCabecalho(), BorderLayout.NORTH);
        p.add(painelCentral, BorderLayout.CENTER);
        return p;
    }

    private JPanel criarCentro(){
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(criarBoasVindas());
        p.add(criarCards());
        p.add(criarEstoque());
        return p;
    }

    private JPanel criarCabecalho() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                new EmptyBorder(8, 12, 8, 12)));

        JLabel logo = new JLabel("CineDesk");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(VINHO);

        JLabel subtitulo = new JLabel("Controle de Estoque da Bomboniere");
        subtitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        subtitulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Color.DARK_GRAY),
                new EmptyBorder(0, 10, 0, 0)));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);
        esquerda.add(logo);
        esquerda.add(subtitulo);

        String nome = "Usuário não logado";
        if (Sessao.isLogado()) {
            nome = Sessao.getFuncionarioLogado().getNome();
        }
        JLabel user = new JLabel("<html><b>" + nome + "</b><br>Perfil: Operador</html>");
        p.add(esquerda, BorderLayout.WEST);
        p.add(user, BorderLayout.EAST);
        return p;
    }

    private JPanel criarBoasVindas() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBorder(new TitledBorder("Bem vindo(a) ao CineDesk"));
        p.add(new JLabel("<html><b>Sistema de Controle de Estoque da Bomboniere.</b><br>"
                + "Aqui você pode gerenciar os produtos, clientes, estoque e gerar relatórios.</html>"));
        return p;
    }

    private JPanel criarCards() {
        JPanel p = new JPanel(new GridLayout(1, 4, 10, 0));
        lblTotalProdutos = new JLabel("0", SwingConstants.CENTER);
        lblEstoqueBaixo = new JLabel("0", SwingConstants.CENTER);
        lblEntradasRecentes = new JLabel("0", SwingConstants.CENTER);
        lblTotalClientes = new JLabel("0", SwingConstants.CENTER);
        p.add(card("Total de Produtos", lblTotalProdutos));
        p.add(card("Estoque Baixo", lblEstoqueBaixo));
        p.add(card("Entradas Recentes (7 dias)", lblEntradasRecentes));
        p.add(card("Total de Clientes", lblTotalClientes));
        return p;
    }

    private JPanel card(String titulo, JLabel valor) {
        JPanel c = new JPanel(new GridLayout(2, 1));
        c.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JLabel t = new JLabel(titulo, SwingConstants.CENTER);
        valor.setFont(new Font("SansSerif", Font.BOLD, 22));
        c.add(t);
        c.add(valor);
        return c;
    }

    private JPanel criarEstoque(){
        JPanel p = new JPanel(new BorderLayout(0,5));
        p.setBorder(new TitledBorder("Produtos em Estoque"));

        JPanel filtros = new JPanel(new BorderLayout(5,0));
        txtPesquisa = new JTextField();
        cbFiltro = new JComboBox<>(new String[]{"Todos", "Normal", "Crítico"});
        filtros.add(txtPesquisa, BorderLayout.CENTER);
        filtros.add(cbFiltro, BorderLayout.EAST);

        modelo = new DefaultTableModel(
                new String[]{"Código", "Produto", "Categoria", "Quantidade", "Preço Unitário", "Estoque Mínimo", "Status"}, 0){
            @Override public boolean isCellEditable(int r, int c){return  false;}
        };
        tabela = new JTable(modelo);
        tabela.getTableHeader().setBackground(VINHO);
        tabela.getTableHeader().setForeground(Color.WHITE);
        sorter = new TableRowSorter<>(modelo);
        tabela.setRowSorter(sorter);

        txtPesquisa.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        cbFiltro.addActionListener(e -> filtrar());

        p.add(filtros, BorderLayout.NORTH);
        p.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return p;
    }

    private void atualizarInicio(){
        try {
            ResumoInicio resumo = inicioService.carregarResumo();
            lblTotalProdutos.setText(String.valueOf(resumo.totalProdutos()));
            lblEstoqueBaixo.setText(String.valueOf(resumo.estoqueBaixo()));
            lblEntradasRecentes.setText(String.valueOf(resumo.entradaRecentes()));
            lblTotalClientes.setText(String.valueOf(resumo.totalClientes()));

            modelo.setRowCount(0);
            for (Produto p : inicioService.listarProdutosAtivos()) {
                modelo.addRow(new Object[]{
                        p.getCodigo(),
                        p.getNome(),
                        p.getCategoria().getNome(),
                        p.getQuantidade(),
                        FormatadorUtil.moeda(p.getPrecoUnitario()),
                        p.getEstoqueMinimo(),
                        p.isEstoqueCritico() ? "Crítico" : "Normal"
                });
            }
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrar() {
        List<RowFilter<DefaultTableModel, Integer>> filtros = new ArrayList<>();

        String texto = txtPesquisa.getText().trim();
        if (!texto.isEmpty()) {
            filtros.add(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }

        String status = (String) cbFiltro.getSelectedItem();
        if (!"Todos".equals(status)) {
            filtros.add(RowFilter.regexFilter("^" + status + "$", 6));
        }

        sorter.setRowFilter(RowFilter.andFilter(filtros));
    }

    private JPanel criarRodape(){
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(3,8,3,8));
        p.add(new JLabel("CineDesk - Controle de Estoque de Bomboniere"), BorderLayout.WEST);
        return p;
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new  TelaInicio().setVisible(true));
    }
}

