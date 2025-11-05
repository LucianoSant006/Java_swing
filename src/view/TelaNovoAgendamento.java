package view;

import controller.AgendamentoController;
import controller.DadosCadastroController;
import model.*; // Importa tudo
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ItemEvent;
import javax.swing.*;


public class TelaNovoAgendamento extends JDialog {

    private JComboBox<Cliente> comboCliente;
    private JComboBox<CategoriaServico> comboCategoria; // NOVO
    private JComboBox<Servico> comboServico;
    private JComboBox<Funcionario> comboFuncionario;
    private JTextField txtDataHora;
    private JButton btnSalvar, btnCancelar;

    private AgendamentoController agendamentoController;
    private DadosCadastroController dadosController;

    public TelaNovoAgendamento(JFrame owner, AgendamentoController agendamentoController, DadosCadastroController dadosController) {
        super(owner, "Novo Agendamento", true);
        this.agendamentoController = agendamentoController;
        this.dadosController = dadosController;

        setSize(550, 350);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // --- Painel do Formulário ---
        JPanel painelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Cliente
        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        comboCliente = new JComboBox<>();
        painelForm.add(comboCliente, gbc);

        // ROBUSTO: Categoria
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        painelForm.add(new JLabel("Categoria:"), gbc);
        gbc.gridx = 1;
        comboCategoria = new JComboBox<>();
        painelForm.add(comboCategoria, gbc);

        // Serviço
        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(new JLabel("Serviço:"), gbc);
        gbc.gridx = 1;
        comboServico = new JComboBox<>();
        painelForm.add(comboServico, gbc);

        // Funcionário
        gbc.gridx = 0; gbc.gridy = 3;
        painelForm.add(new JLabel("Profissional:"), gbc);
        gbc.gridx = 1;
        comboFuncionario = new JComboBox<>();
        painelForm.add(comboFuncionario, gbc);

        // Data/Hora
        gbc.gridx = 0; gbc.gridy = 4;
        painelForm.add(new JLabel("Data/Hora (dd/MM/aaaa HH:mm):"), gbc);
        gbc.gridx = 1;
        txtDataHora = new JTextField();
        painelForm.add(txtDataHora, gbc);

        add(painelForm, BorderLayout.CENTER);

        // --- Painel de Botões ---
        JPanel painelBotoes = new JPanel();
        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        add(painelBotoes, BorderLayout.SOUTH);

        // --- Ações ---
        btnSalvar.addActionListener(e -> salvarAgendamento());
        btnCancelar.addActionListener(e -> dispose());
        
        // ROBUSTO: Evento que dispara a "mágica" da combo em cascata
        comboCategoria.addItemListener(e -> {
            // Se o estado do item MUDOU PARA SELECIONADO
            if (e.getStateChange() == ItemEvent.SELECTED) {
                atualizarCombosDependentes();
            }
        });

        // Carrega os dados iniciais
        carregarCombosIniciais();
    }

    /**
     * Carrega as combos que não dependem de ninguém (Cliente e Categoria)
     */
    private void carregarCombosIniciais() {
        // Carrega Clientes
        comboCliente.setModel(new DefaultComboBoxModel<>(
                dadosController.buscarClientes().toArray(new Cliente[0])
        ));
        
        // Carrega Categorias (adicionando um item "Selecione")
        DefaultComboBoxModel<CategoriaServico> modelCategoria = new DefaultComboBoxModel<>();
        modelCategoria.addElement(null); // Adiciona um nulo (será tratado)
        dadosController.buscarCategorias().forEach(modelCategoria::addElement);
        comboCategoria.setModel(modelCategoria);
        
        // Limpa as combos dependentes
        comboServico.setModel(new DefaultComboBoxModel<>());
        comboFuncionario.setModel(new DefaultComboBoxModel<>());
    }
    
    /**
     * ROBUSTO: Atualiza as combos de Serviço e Funcionário
     * baseado na Categoria selecionada.
     */
    private void atualizarCombosDependentes() {
        CategoriaServico categoriaSelecionada = (CategoriaServico) comboCategoria.getSelectedItem();

        // Limpa combos
        comboServico.setModel(new DefaultComboBoxModel<>());
        comboFuncionario.setModel(new DefaultComboBoxModel<>());
        
        if (categoriaSelecionada != null) {
            // Busca e popula serviços
            DefaultComboBoxModel<Servico> modelServico = new DefaultComboBoxModel<>();
            dadosController.buscarServicosPorCategoria(categoriaSelecionada)
                    .forEach(modelServico::addElement);
            comboServico.setModel(modelServico);
            
            // Busca e popula funcionários
            DefaultComboBoxModel<Funcionario> modelFuncionario = new DefaultComboBoxModel<>();
            dadosController.buscarFuncionariosPorCategoria(categoriaSelecionada)
                    .forEach(modelFuncionario::addElement);
            comboFuncionario.setModel(modelFuncionario);
        }
    }

    /**
     * Coleta os dados do formulário e envia para o Controller salvar.
     */
    private void salvarAgendamento() {
        try {
            Cliente cliente = (Cliente) comboCliente.getSelectedItem();
            Funcionario func = (Funcionario) comboFuncionario.getSelectedItem();
            Servico servico = (Servico) comboServico.getSelectedItem();
            String dataHora = txtDataHora.getText();

            // Envia para o controller
            agendamentoController.salvarAgendamento(cliente, func, servico, dataHora);
            
            JOptionPane.showMessageDialog(this, "Agendamento salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose(); 

        } catch (Exception e) {
            // Captura qualquer erro do Controller (validação, regra de negócio)
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro ao Salvar", JOptionPane.ERROR_MESSAGE);
        }
    }
}
