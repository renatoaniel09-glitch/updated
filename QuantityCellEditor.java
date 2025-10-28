import java.awt.Component;
import java.awt.FlowLayout;
import java.util.Map;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class QuantityCellEditor extends AbstractCellEditor implements TableCellEditor {
    private final JPanel panel;
    private final JLabel qtyLabel;
    private final JButton minusBtn;
    private final JButton plusBtn;

    private int currentQty;
    private String productName;
    private int originalStock;

    private final Map<String, Integer> productStocks;
    private final Map<String, Double> productPrices;
    private final Runnable stockUpdater;
    private JTable table; // Add a reference to the table
    private final Runnable cartBadgeUpdater;

    public QuantityCellEditor(Map<String, Integer> stocks, Map<String, Double> prices, Runnable onStockUpdate, Runnable onBadgeUpdate) {
        this.productStocks = stocks;
        this.productPrices = prices;
        this.stockUpdater = onStockUpdate;
        this.cartBadgeUpdater = onBadgeUpdate;

        panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        qtyLabel = new JLabel();
        minusBtn = new JButton("-");
        plusBtn = new JButton("+");

        panel.add(minusBtn);
        panel.add(qtyLabel);
        panel.add(plusBtn);

        minusBtn.addActionListener(e -> {
            if (currentQty > 1) {
                currentQty--;
                qtyLabel.setText(String.valueOf(currentQty));
                productStocks.put(productName, productStocks.get(productName) + 1); // Return one to stock
                fireEditingStopped(); // Important: tells the table the edit is done
            }
        });

        plusBtn.addActionListener(e -> {
            // The available stock for this item is its original stock + what's already in the cart
            int availableStock = productStocks.get(productName) + currentQty;
            if (currentQty < availableStock) {
                currentQty++;
                qtyLabel.setText(String.valueOf(currentQty));
                productStocks.put(productName, productStocks.get(productName) - 1); // Take one from stock
                fireEditingStopped(); // Important: tells the table the edit is done
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.currentQty = (Integer) value;
        this.table = table; // Store the table reference
        this.productName = (String) table.getValueAt(row, 2); // Product name is in column 2
        
        qtyLabel.setText(String.valueOf(currentQty));
        panel.setBackground(table.getSelectionBackground());

        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        stockUpdater.run();
        cartBadgeUpdater.run();

        // --- FIX: Update the price in the table model ---
        if (table != null) {
            int row = table.getEditingRow();
            if (row != -1) {
                double price = productPrices.getOrDefault(productName, 0.0);
                String newPriceString = "₱ " + String.format("%,.2f", price * currentQty);
                table.getModel().setValueAt(newPriceString, row, 4); // Price is in column 4
            }
        }
        return currentQty;
    }
}
