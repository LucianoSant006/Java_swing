package view;

// Imports do Java AWT (Layouts, Cores, etc.)
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

// Imports do Java Swing (Componentes Gráficos)
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities; // Necessário para a correção do bug
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

// Imports das outras camadas do projeto
import controller.AgendamentoController;
import controller.DadosCadastroController;
import model.*; // Importa TODOS os models (Cliente, Funcionario, Servico, etc.)
import view.StatusCellRenderer; // Importa o renderizador de cor da tabela

/**
 * MODIFICADO: A Tela Principal agora usa JTabbedPane (Abas) e tem CRUD completo.
 */
public class TelaPrincipal extends JFrame {

    private AgendamentoController controller;
    private DadosCadastroController dadosController;

    // --- Componentes das Abas ---
    
    // Aba Agenda
    private JTable tabelaAgenda;
    private DefaultTableModel modelAgenda;
    private List<Agendamento> agendamentosAtuais;

    // Aba Histórico
    private JTable tabelaHistorico;
    private DefaultTableModel modelHistorico;
    private List<Agendamento> historicoAtual;
    private JTextField txtDataInicio, txtDataFim;
    
    // Aba Dashboard
    private JLabel lblPendentesTotal, lblPendentesHoje, lblConcluidosMes, lblValorMes;
    
    // Aba Cadastro (Listas) - ADICIONADO
    private JList<Cliente> listaClientes;
    private DefaultListModel<Cliente> modelClientes;
    // NOVAS LISTAS
    private JList<Funcionario> listaFuncionarios;
    private DefaultListModel<Funcionario> modelFuncionarios;
    private JList<Servico> listaServicos;
    private DefaultListModel<Servico> modelServicos;
    private JList<CategoriaServico> listaCategorias;
    private DefaultListModel<CategoriaServico> modelCategorias;
    

    public TelaPrincipal() {
        this.controller = new AgendamentoController();
        this.dadosController = new DadosCadastroController();

        setTitle(dadosController.getNomeDaMarca());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        
        tabbedPane.addTab("Agenda (Pendentes)", criarPainelAgenda());
        tabbedPane.addTab("Histórico", criarPainelHistorico());
        tabbedPane.addTab("Cadastro", criarPainelCadastro()); // MODIFICADO
        tabbedPane.addTab("Dashboard", criarPainelDashboard());
        
        add(tabbedPane);
        
        // MODIFICADO: Listener agora chama 'atualizarListasCadastro'
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 0) { // Aba Agenda
                atualizarTabelaAgenda();
            } else if (selectedIndex == 1) { // Aba Histórico
                atualizarTabelaHistorico();
            } else if (selectedIndex == 2) { // Aba Cadastro
                atualizarListasCadastro(); // ATUALIZADO
            } else if (selectedIndex == 3) { // Aba Dashboard
                atualizarDashboard();
            }
        });

        atualizarTabelaAgenda();
    }
    
    // --- 1. PAINEL DA ABA "AGENDA" ---
    private JPanel criarPainelAgenda() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel painelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovoAgendamento = new JButton("Novo Agendamento");
        btnNovoAgendamento.addActionListener(e -> abrirTelaNovoAgendamento());
        painelNorte.add(btnNovoAgendamento);
        painel.add(painelNorte, BorderLayout.NORTH);
        String[] colunas = {"ID", "Data/Hora", "Cliente", "Serviço", "Profissional", "Valor"};
        modelAgenda = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelaAgenda = new JTable(modelAgenda);
        tabelaAgenda.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(tabelaAgenda), BorderLayout.CENTER);
        JPanel painelSul = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnFinalizar = new JButton("Finalizar Selecionado");
        JButton btnCancelar = new JButton("Cancelar Selecionado");
        painelSul.add(btnFinalizar);
        painelSul.add(btnCancelar);
        painel.add(painelSul, BorderLayout.SOUTH);
        btnFinalizar.addActionListener(e -> finalizarAgendamento());
        btnCancelar.addActionListener(e -> cancelarAgendamento());
        return painel;
    }
    
    // --- 2. PAINEL DA ABA "HISTÓRICO" ---
    private JPanel criarPainelHistorico() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel painelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelFiltro.add(new JLabel("Data Início (dd/mm/aaaa):"));
        txtDataInicio = new JTextField(10);
        painelFiltro.add(txtDataInicio);
        painelFiltro.add(new JLabel("Data Fim (dd/mm/aaaa):"));
        txtDataFim = new JTextField(10);
        painelFiltro.add(txtDataFim);
        JButton btnFiltrar = new JButton("Filtrar");
        btnFiltrar.addActionListener(e -> atualizarTabelaHistorico());
        painelFiltro.add(btnFiltrar);
        painel.add(painelFiltro, BorderLayout.NORTH);
        String[] colunas = {"ID", "Data/Hora", "Cliente", "Serviço", "Profissional", "Valor", "Status"};
        modelHistorico = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelaHistorico = new JTable(modelHistorico);
        tabelaHistorico.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
        painel.add(new JScrollPane(tabelaHistorico), BorderLayout.CENTER);
        return painel;
    }

    // --- 3. PAINEL DA ABA "CADASTRO" (CRUD COMPLETO) ---
    private JPanel criarPainelCadastro() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Painel de Clientes
        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(criarPainelCrudClientes(), gbc);
        
        // Painel de Funcionários (NÃO USA MAIS O "criarPainelCrudSimples")
        gbc.gridx = 1; gbc.gridy = 0;
        painel.add(criarPainelCrudFuncionarios(), gbc);
        
        // Painel de Serviços (NÃO USA MAIS O "criarPainelCrudSimples")
        gbc.gridx = 0; gbc.gridy = 1;
        painel.add(criarPainelCrudServicos(), gbc);

        // Painel de Categorias (NOVO)
        gbc.gridx = 1; gbc.gridy = 1;
        painel.add(criarPainelCrudCategorias(), gbc);

        return painel;
    }
    
    // Sub-painel para o CRUD de Clientes
    private JPanel criarPainelCrudClientes() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Gerenciar Clientes"));
        
        modelClientes = new DefaultListModel<>();
        listaClientes = new JList<>(modelClientes);
        listaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(listaClientes), BorderLayout.CENTER);
        
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        
        btnNovo.addActionListener(e -> abrirFormCliente(null));
        btnEditar.addActionListener(e -> {
            Cliente sel = listaClientes.getSelectedValue();
            if (sel != null) abrirFormCliente(sel);
            else JOptionPane.showMessageDialog(this, "Selecione um cliente.");
        });
        btnExcluir.addActionListener(e -> excluirCliente());
        
        return painel;
    }
    
    // NOVO: Sub-painel para o CRUD de Funcionários
    private JPanel criarPainelCrudFuncionarios() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Gerenciar Funcionários"));
        
        modelFuncionarios = new DefaultListModel<>();
        listaFuncionarios = new JList<>(modelFuncionarios);
        listaFuncionarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(listaFuncionarios), BorderLayout.CENTER);
        
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        
        btnNovo.addActionListener(e -> abrirFormFuncionario(null));
        btnEditar.addActionListener(e -> {
            Funcionario sel = listaFuncionarios.getSelectedValue();
            if (sel != null) abrirFormFuncionario(sel);
            else JOptionPane.showMessageDialog(this, "Selecione um funcionário.");
        });
        btnExcluir.addActionListener(e -> excluirFuncionario());
        
        return painel;
    }
    
    // NOVO: Sub-painel para o CRUD de Serviços
    private JPanel criarPainelCrudServicos() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Gerenciar Serviços"));
        
        modelServicos = new DefaultListModel<>();
        listaServicos = new JList<>(modelServicos);
        listaServicos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(listaServicos), BorderLayout.CENTER);
        
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        
        btnNovo.addActionListener(e -> abrirFormServico(null));
        btnEditar.addActionListener(e -> {
            Servico sel = listaServicos.getSelectedValue();
            if (sel != null) abrirFormServico(sel);
            else JOptionPane.showMessageDialog(this, "Selecione um serviço.");
        });
        btnExcluir.addActionListener(e -> excluirServico());
        
        return painel;
    }
    
    // NOVO: Sub-painel para o CRUD de Categorias
    private JPanel criarPainelCrudCategorias() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Gerenciar Categorias"));
        
        modelCategorias = new DefaultListModel<>();
        listaCategorias = new JList<>(modelCategorias);
        listaCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        painel.add(new JScrollPane(listaCategorias), BorderLayout.CENTER);
        
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Editar");
        JButton btnExcluir = new JButton("Excluir");
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painel.add(painelBotoes, BorderLayout.SOUTH);
        
        btnNovo.addActionListener(e -> abrirFormCategoria(null));
        btnEditar.addActionListener(e -> {
            CategoriaServico sel = listaCategorias.getSelectedValue();
            if (sel != null) abrirFormCategoria(sel);
            else JOptionPane.showMessageDialog(this, "Selecione uma categoria.");
        });
        btnExcluir.addActionListener(e -> excluirCategoria());
        
        return painel;
    }

    // --- 4. PAINEL DA ABA "DASHBOARD" ("Soma") ---
    private JPanel criarPainelDashboard() {
        JPanel painel = new JPanel(new GridLayout(2, 2, 20, 20));
        painel.setBorder(new EmptyBorder(20, 20, 20, 20));
        lblPendentesTotal = criarCaixaDashboard("Pendentes (Total)", "0", Color.ORANGE);
        lblPendentesHoje = criarCaixaDashboard("Pendentes (Hoje)", "0", Color.CYAN);
        lblConcluidosMes = criarCaixaDashboard("Concluídos (Mês Atual)", "0", Color.GREEN);
        lblValorMes = criarCaixaDashboard("Faturamento (Mês Atual)", "R$ 0,00", Color.GREEN);
        painel.add(lblPendentesTotal);
        painel.add(lblPendentesHoje);
        painel.add(lblConcluidosMes);
        painel.add(lblValorMes);
        return painel;
    }
    
    private JLabel criarCaixaDashboard(String titulo, String valorInicial, Color corFundo) {
        JLabel label = new JLabel("<html><div style='text-align: center;'>"
                + "<span style='font-size: 12pt;'>" + titulo + "</span><br>"
                + "<b style='font-size: 20pt;'>" + valorInicial + "</b>"
                + "</div></html>");
        label.setOpaque(true);
        label.setBackground(corFundo.brighter());
        label.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(corFundo.darker(), 2),
                "", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION,
                null, corFundo.darker()));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(200, 100));
        return label;
    }
    
    // --- MÉTODOS DE CONTROLE E ATUALIZAÇÃO ---

    private void atualizarTabelaAgenda() {
        modelAgenda.setRowCount(0);
        this.agendamentosAtuais = controller.buscarAgendamentos(
                Arrays.asList(StatusAgendamento.PENDENTE), null, null);
        
        for (Agendamento a : agendamentosAtuais) {
            modelAgenda.addRow(new Object[]{
                a.getId(), a.getDataHoraFormatada(),
                a.getCliente().getNome(), a.getServico().getNome(),
                a.getFuncionario().getNome(),
                String.format("R$ %.2f", a.getServico().getPreco())
            });
        }
    }
    
    private void atualizarTabelaHistorico() {
        modelHistorico.setRowCount(0);
        this.historicoAtual = controller.buscarAgendamentos(
                Arrays.asList(StatusAgendamento.CONCLUIDO, StatusAgendamento.CANCELADO),
                txtDataInicio.getText(), txtDataFim.getText());
        
        for (Agendamento a : historicoAtual) {
            modelHistorico.addRow(new Object[]{
                a.getId(), a.getDataHoraFormatada(),
                a.getCliente().getNome(), a.getServico().getNome(),
                a.getFuncionario().getNome(),
                String.format("R$ %.2f", a.getServico().getPreco()),
                a.getStatus() 
            });
        }
    }
    
    // MODIFICADO: Atualiza Aba 3: Cadastro (TODAS as listas)
    private void atualizarListasCadastro() {
        modelClientes.clear();
        dadosController.buscarClientes().forEach(modelClientes::addElement);
        
        modelFuncionarios.clear();
        dadosController.buscarFuncionarios().forEach(modelFuncionarios::addElement);
        
        modelServicos.clear();
        dadosController.buscarServicos().forEach(modelServicos::addElement);
        
        modelCategorias.clear();
        dadosController.buscarCategorias().forEach(modelCategorias::addElement);
    }
    
    private void atualizarDashboard() {
        long pendentesTotal = controller.getContagemPendentes();
        long pendentesHoje = controller.getContagemPendentesHoje();
        Map<String, Double> estMes = controller.getEstatisticasMesAtual();
        
        lblPendentesTotal.setText(formatarTextoDashboard("Pendentes (Total)", String.valueOf(pendentesTotal)));
        lblPendentesHoje.setText(formatarTextoDashboard("Pendentes (Hoje)", String.valueOf(pendentesHoje)));
        lblConcluidosMes.setText(formatarTextoDashboard("Concluídos (Mês Atual)", String.valueOf(estMes.get("totalConcluidos").longValue())));
        lblValorMes.setText(formatarTextoDashboard("Faturamento (Mês Atual)", String.format("R$ %.2f", estMes.get("valorTotal"))));
    }
    
    private String formatarTextoDashboard(String titulo, String valor) {
        return "<html><div style='text-align: center;'>"
                + "<span style='font-size: 12pt;'>" + titulo + "</span><br>"
                + "<b style='font-size: 20pt;'>" + valor + "</b>"
                + "</div></html>";
    }

    // --- AÇÕES (Agenda) ---
    
    private void abrirTelaNovoAgendamento() {
        // CORREÇÃO: Passa 'this' (o JFrame) como "dono"
        TelaNovoAgendamento telaNovo = new TelaNovoAgendamento(this, controller, dadosController);
        telaNovo.setVisible(true);
        atualizarTabelaAgenda();
        atualizarDashboard();
    }
    
    private Agendamento getAgendamentoSelecionadoNaAgenda() {
        int linhaSelecionada = tabelaAgenda.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um agendamento na tabela 'Agenda'.", "Erro", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return agendamentosAtuais.get(linhaSelecionada);
    }
    
    private void finalizarAgendamento() {
        Agendamento selecionado = getAgendamentoSelecionadoNaAgenda();
        if (selecionado == null) return;
        try {
            controller.finalizarAgendamento(selecionado);
            JOptionPane.showMessageDialog(this, "Agendamento finalizado!");
            atualizarTabelaAgenda();
            atualizarDashboard();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarAgendamento() {
        Agendamento selecionado = getAgendamentoSelecionadoNaAgenda();
        if (selecionado == null) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, "Tem certeza?", "Confirmação", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.cancelarAgendamento(selecionado);
                JOptionPane.showMessageDialog(this, "Agendamento cancelado!");
                atualizarTabelaAgenda();
                atualizarDashboard();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // --- AÇÕES CRUD (Aba Cadastro) ---
    
    // (O método 'getDialogOwner' foi REMOVIDO)
    
    // Cliente (CORRIGIDO)
    private void abrirFormCliente(Cliente cliente) {
        // CORREÇÃO: Passa 'this' (o JFrame) como "dono"
        TelaFormCliente form = new TelaFormCliente(this, dadosController, cliente);
        form.setVisible(true);
        atualizarListasCadastro();
    }
    
    private void excluirCliente() {
        Cliente sel = listaClientes.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente."); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Excluir " + sel.getNome() + "?", "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dadosController.removerCliente(sel);
                JOptionPane.showMessageDialog(this, "Cliente excluído!");
                atualizarListasCadastro();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // NOVO: Funcionário (CORRIGIDO)
    private void abrirFormFuncionario(Funcionario func) {
        // CORREÇÃO: Passa 'this' (o JFrame) como "dono"
        TelaFormFuncionario form = new TelaFormFuncionario(this, dadosController, func);
        form.setVisible(true);
        atualizarListasCadastro();
    }
    
    private void excluirFuncionario() {
        Funcionario sel = listaFuncionarios.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecione um funcionário."); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Excluir " + sel.getNome() + "?", "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dadosController.removerFuncionario(sel);
                JOptionPane.showMessageDialog(this, "Funcionário excluído!");
                atualizarListasCadastro();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // NOVO: Serviço (CORRIGIDO)
    private void abrirFormServico(Servico servico) {
        // CORREÇÃO: Passa 'this' (o JFrame) como "dono"
        TelaFormServico form = new TelaFormServico(this, dadosController, servico);
        form.setVisible(true);
        atualizarListasCadastro();
    }
    
    private void excluirServico() {
        Servico sel = listaServicos.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecione um serviço."); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Excluir " + sel.getNome() + "?", "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dadosController.removerServico(sel);
                JOptionPane.showMessageDialog(this, "Serviço excluído!");
                atualizarListasCadastro();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // NOVO: Categoria (CORRIGIDO)
    private void abrirFormCategoria(CategoriaServico cat) {
        // CORREÇÃO: Passa 'this' (o JFrame) como "dono"
        TelaFormCategoria form = new TelaFormCategoria(this, dadosController, cat);
        form.setVisible(true);
        atualizarListasCadastro();
    }
    
    private void excluirCategoria() {
        CategoriaServico sel = listaCategorias.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria."); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Excluir " + sel.getNome() + "?", "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                dadosController.removerCategoria(sel);
                JOptionPane.showMessageDialog(this, "Categoria excluída!");
                atualizarListasCadastro();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}