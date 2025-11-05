package view;

import controller.DadosCadastroController;
import model.CategoriaServico;
import model.Servico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

/**
 * Formulário (JDialog) para Adicionar/Editar Serviço.
 */
public class TelaFormServico extends JDialog {

    private JTextField txtNome, txtPreco;
    private JComboBox<CategoriaServico> comboCategoria;
    private JButton btnSalvar, btnCancelar;
    
    private DadosCadastroController controller;
    private Servico servicoParaEditar;

    public TelaFormServico(JFrame owner, DadosCadastroController controller, Servico servico) {
        super(owner, "Formulário de Serviço", true);
        this.controller = controller;
        this.servicoParaEditar = servico;
        
        setSize(400, 250);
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
        painelForm.add(new JLabel("Preço (ex: 50.00):"), gbc);
        gbc.gridx = 1;
        txtPreco = new JTextField(20);
        painelForm.add(txtPreco, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        painelForm.add(new JLabel("Categoria:"), gbc);
        gbc.gridx = 1;
        comboCategoria = new JComboBox<>();
        painelForm.add(comboCategoria, gbc);

        add(painelForm, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        add(painelBotoes, BorderLayout.SOUTH);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
        
        carregarCombos();
        
        if (servicoParaEditar != null) {
            preencherFormulario();
        }
    }
    
    private void carregarCombos() {
        DefaultComboBoxModel<CategoriaServico> modelCategoria = new DefaultComboBoxModel<>();
        controller.buscarCategorias().forEach(modelCategoria::addElement);
        comboCategoria.setModel(modelCategoria);
    }
    
    private void preencherFormulario() {
        txtNome.setText(servicoParaEditar.getNome());
        txtPreco.setText(String.format("%.2f", servicoParaEditar.getPreco()).replace(",", "."));
        comboCategoria.setSelectedItem(servicoParaEditar.getCategoria());
    }

    private void salvar() {
        try {
            String nome = txtNome.getText();
            double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
            CategoriaServico categoria = (CategoriaServico) comboCategoria.getSelectedItem();
            
            Servico servico;
            if (servicoParaEditar == null) {
                servico = new Servico(nome, preco, categoria);
            } else {
                servico = servicoParaEditar;
                servico.setNome(nome);
                servico.setPreco(preco);
                servico.setCategoria(categoria);
            }

            controller.salvarServico(servico);
            
            JOptionPane.showMessageDialog(this, "Serviço salvo com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Erro no Preço: " + e.getMessage(), "Erro de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}