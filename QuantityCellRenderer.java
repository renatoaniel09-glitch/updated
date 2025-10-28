import java.awt.Component;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class QuantityCellRenderer extends JPanel implements TableCellRenderer {
    private final JLabel qtyLabel = new JLabel();
    private final JButton minusBtn = new JButton("-");
    private final JButton plusBtn = new JButton("+");

    public QuantityCellRenderer() {
        super(new FlowLayout(FlowLayout.CENTER, 5, 0));
        setOpaque(true); // Important for background colors to be painted
        add(minusBtn);
        add(qtyLabel);
        add(plusBtn);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        qtyLabel.setText(value != null ? value.toString() : "");

        // Set background and foreground colors based on selection
        setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
        setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());

        return this;
    }
}
