package view;

import controller.DadosCadastroController;
import model.Cliente;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

/**
 * NOVO: Formulário (JDialog) para Adicionar/Editar Cliente.
 */
public class TelaFormCliente extends JDialog {

    private JTextField txtNome, txtTelefone, txtCpf, txtEmail;
    private JButton btnSalvar, btnCancelar;
    
    private DadosCadastroController controller;
    private Cliente clienteParaEditar; // Se for nulo, é um novo cliente

    public TelaFormCliente(JFrame owner, DadosCadastroController controller, Cliente cliente) {
        super(owner, "Formulário de Cliente", true);
        this.controller = controller;
        this.clienteParaEditar = cliente; // Pode ser nulo
        
        setSize(400, 250);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // --- Painel do Formulário ---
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
        painelForm.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        painelForm.add(txtEmail, gbc);

        add(painelForm, BorderLayout.CENTER);

        // --- Painel de Botões ---
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        add(painelBotoes, BorderLayout.SOUTH);

        // --- Ações ---
        btnSalvar.addActionListener(e -> salvarCliente());
        btnCancelar.addActionListener(e -> dispose());
        
        // Se for edição, preenche o formulário
        if (clienteParaEditar != null) {
            preencherFormulario();
        }
    }
    
    private void preencherFormulario() {
        txtNome.setText(clienteParaEditar.getNome());
        txtCpf.setText(clienteParaEditar.getCpf());
        txtTelefone.setText(clienteParaEditar.getTelefone());
        txtEmail.setText(clienteParaEditar.getEmail());
    }

    private void salvarCliente() {
        try {
            Cliente cliente;
            if (clienteParaEditar == null) {
                // É um NOVO cliente
                cliente = new Cliente(
                        txtNome.getText(), 
                        txtTelefone.getText(), 
                        txtCpf.getText(), 
                        txtEmail.getText()
                );
            } else {
                // É uma ATUALIZAÇÃO
                cliente = clienteParaEditar;
                cliente.setNome(txtNome.getText());
                cliente.setCpf(txtCpf.getText());
                cliente.setTelefone(txtTelefone.getText());
                cliente.setEmail(txtEmail.getText());
            }

            // Envia para o Controller
            controller.salvarCliente(cliente);
            
            JOptionPane.showMessageDialog(this, "Cliente salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar cliente: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}