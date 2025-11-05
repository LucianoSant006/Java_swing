package view;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import model.StatusAgendamento;

public class StatusCellRenderer extends DefaultTableCellRenderer {

    // Cores
    private static final Color COR_CONCLUIDO = new Color(200, 255, 200); // Verde claro
    private static final Color COR_CANCELADO = new Color(255, 200, 200); // Vermelho claro
    private static final Color COR_PENDENTE = Color.WHITE;
    private static final Color COR_SELECIONADO = new Color(184, 207, 229); // Azul de seleção

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, 
            boolean isSelected, boolean hasFocus, int row, int column) {
        
        // Chama o método da classe pai (pinta o fundo, texto, etc.)
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (value instanceof StatusAgendamento) {
            StatusAgendamento status = (StatusAgendamento) value;

            if (isSelected) {
                // Se estiver selecionada, usa a cor de seleção
                c.setBackground(COR_SELECIONADO);
            } else {
                // Se não, pinta a cor customizada
                switch (status) {
                    case CONCLUIDO:
                        c.setBackground(COR_CONCLUIDO);
                        break;
                    case CANCELADO:
                        c.setBackground(COR_CANCELADO);
                        break;
                    case PENDENTE:
                    default:
                        c.setBackground(COR_PENDENTE);
                        break;
                }
            }
        } else {
            // Caso o valor não seja um Status (fallback)
            c.setBackground(isSelected ? COR_SELECIONADO : Color.WHITE);
        }
        
        return c;
    }
}