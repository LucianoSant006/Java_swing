package view;

import controller.DadosCadastroController;
import model.CategoriaServico;
import model.Funcionario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Tela (JDialog) para o formulário de Adicionar/Editar Funcionário.
 */
public class TelaFormFuncionario extends JDialog {

    private JTextField txtNome, txtTelefone, txtCpf, txtCargo;
    private JList<CategoriaServico> listaCategorias;
    private DefaultListModel<CategoriaServico> modelCategorias;
    private JButton btnSalvar, btnCancelar;
    
    private DadosCadastroController controller;
    private Funcionario funcionarioParaEditar;

    public TelaFormFuncionario(JFrame owner, DadosCadastroController controller, Funcionario funcionario) {
        super(owner, "Formulário de Funcionário", true);
        this.controller = controller;
        this.funcionarioParaEditar = funcionario;
        
        setSize(500, 400);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        painelForm.add(new JLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNome = new JTextField(20);
        painelForm.add(txtNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        painelForm.add(new JLabel("CPF:"), gbc);
        gbc.gridx = 1;
        txtCpf = new JTextField(20);
        painelForm.add(txtCpf, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(new JLabel("Telefone:"), gbc);
        gbc.gridx = 1;
        txtTelefone = new JTextField(20);
        painelForm.add(txtTelefone, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        painelForm.add(new JLabel("Cargo:"), gbc);
        gbc.gridx = 1;
        txtCargo = new JTextField(20);
        painelForm.add(txtCargo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.anchor = GridBagConstraints.NORTH;
        painelForm.add(new JLabel("Categorias que Atende:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        modelCategorias = new DefaultListModel<>();
        listaCategorias = new JList<>(modelCategorias);
        listaCategorias.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        painelForm.add(new JScrollPane(listaCategorias), gbc);

        add(painelForm, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        add(painelBotoes, BorderLayout.SOUTH);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
        
        carregarCategorias();
        
        if (funcionarioParaEditar != null) {
            preencherFormulario();
        }
    }
    
    private void carregarCategorias() {
        modelCategorias.clear();
        controller.buscarCategorias().forEach(modelCategorias::addElement);
    }
    
    private void preencherFormulario() {
        txtNome.setText(funcionarioParaEditar.getNome());
        txtCpf.setText(funcionarioParaEditar.getCpf());
        txtTelefone.setText(funcionarioParaEditar.getTelefone());
        txtCargo.setText(funcionarioParaEditar.getCargo());
        
        List<CategoriaServico> categoriasAtendidas = funcionarioParaEditar.getCategoriasAtendidas();
        List<Integer> indicesParaSelecionar = new ArrayList<>();
        
        for (int i = 0; i < modelCategorias.getSize(); i++) {
            if (categoriasAtendidas.contains(modelCategorias.getElementAt(i))) {
                indicesParaSelecionar.add(i);
            }
        }
        int[] indices = indicesParaSelecionar.stream().mapToInt(i -> i).toArray();
        listaCategorias.setSelectedIndices(indices);
    }

    private void salvar() {
        try {
            String nome = txtNome.getText();
            String cpf = txtCpf.getText();
            String telefone = txtTelefone.getText();
            String cargo = txtCargo.getText();
            List<CategoriaServico> categoriasSelecionadas = listaCategorias.getSelectedValuesList();
            
            Funcionario func;
            if (funcionarioParaEditar == null) {
                func = new Funcionario(nome, telefone, cpf, cargo);
            } else {
                func = funcionarioParaEditar;
                func.setNome(nome);
                func.setCpf(cpf);
                func.setTelefone(telefone);
                func.setCargo(cargo);
                func.clearCategorias(); 
            }
            
            for (CategoriaServico cat : categoriasSelecionadas) {
                func.addCategoria(cat);
            }

            controller.salvarFuncionario(func);
            
            JOptionPane.showMessageDialog(this, "Funcionário salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}