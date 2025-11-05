package view;

import controller.DadosCadastroController;
import model.CategoriaServico;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.*;

/**
 * Formulário (JDialog) para Adicionar/Editar Categoria.
 */
public class TelaFormCategoria extends JDialog {

    private JTextField txtNome;
    private JButton btnSalvar, btnCancelar;
    
    private DadosCadastroController controller;
    private CategoriaServico categoriaParaEditar;

    public TelaFormCategoria(JFrame owner, DadosCadastroController controller, CategoriaServico categoria) {
        super(owner, "Formulário de Categoria", true);
        this.controller = controller;
        this.categoriaParaEditar = categoria;
        
        setSize(350, 150);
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

        add(painelForm, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSalvar = new JButton("Salvar");
        btnCancelar = new JButton("Cancelar");
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnCancelar);
        add(painelBotoes, BorderLayout.SOUTH);

        btnSalvar.addActionListener(e -> salvar());
        btnCancelar.addActionListener(e -> dispose());
        
        if (categoriaParaEditar != null) {
            txtNome.setText(categoriaParaEditar.getNome());
        }
    }

    private void salvar() {
        try {
            CategoriaServico categoria;
            if (categoriaParaEditar == null) {
                categoria = new CategoriaServico(txtNome.getText());
            } else {
                categoria = categoriaParaEditar;
                categoria.setNome(txtNome.getText());
            }

            controller.salvarCategoria(categoria);
            
            JOptionPane.showMessageDialog(this, "Categoria salva com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}