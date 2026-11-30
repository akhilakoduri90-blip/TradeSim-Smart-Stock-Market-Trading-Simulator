
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TransactionHistory extends JDialog {

    public TransactionHistory(JFrame parent) {

        super(parent, "Transaction History", true);

        setSize(1000, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(15, 23, 42));
        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Trading Transaction History");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "ID", "Symbol", "Type", "Quantity",
                "Price", "Total Amount", "Date & Time"
            }, 0) {

            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setBackground(new Color(30, 41, 59));
        table.setForeground(Color.WHITE);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT * FROM transactions ORDER BY id DESC")) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("symbol"),
                    rs.getString("trade_type"),
                    rs.getInt("quantity"),
                    String.format("$%.2f",
                        rs.getBigDecimal("price")),
                    String.format("$%.2f",
                        rs.getBigDecimal("total_amount")),
                    rs.getTimestamp("trade_date")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        JLabel summary = new JLabel(
            "Total Transactions: " + model.getRowCount());

        summary.setForeground(new Color(56, 189, 248));
        summary.setFont(new Font("Arial", Font.BOLD, 18));

        panel.add(summary, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }
}
