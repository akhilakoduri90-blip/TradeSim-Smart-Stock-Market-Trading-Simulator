
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class Portfolio extends JDialog {

    public Portfolio(JFrame parent) {

        super(parent, "My Portfolio", true);

        setSize(1000, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(15, 15));

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(15, 23, 42));
        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Stock Portfolio");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        panel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Symbol", "Company", "Quantity",
                "Avg Price", "Current Price",
                "Invested", "Current Value", "Profit/Loss"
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

        JLabel summary = new JLabel();
        summary.setForeground(new Color(74, 222, 128));
        summary.setFont(new Font("Arial", Font.BOLD, 16));

        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal totalValue = BigDecimal.ZERO;

        String sql = "SELECT p.symbol, s.company_name, " +
            "p.quantity, p.avg_price, s.price " +
            "FROM portfolio p JOIN stocks s " +
            "ON p.symbol = s.symbol";

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                int quantity = rs.getInt("quantity");

                BigDecimal avg = rs.getBigDecimal("avg_price");
                BigDecimal price = rs.getBigDecimal("price");

                BigDecimal invested = avg.multiply(
                    BigDecimal.valueOf(quantity));

                BigDecimal value = price.multiply(
                    BigDecimal.valueOf(quantity));

                BigDecimal profit = value.subtract(invested);

                totalInvested = totalInvested.add(invested);
                totalValue = totalValue.add(value);

                model.addRow(new Object[]{
                    rs.getString("symbol"),
                    rs.getString("company_name"),
                    quantity,
                    money(avg),
                    money(price),
                    money(invested),
                    money(value),
                    money(profit)
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        summary.setText(
            "Invested: " + money(totalInvested) +
            "   |   Current Value: " + money(totalValue) +
            "   |   Unrealized P/L: " +
            money(totalValue.subtract(totalInvested)));

        panel.add(summary, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }

    private String money(BigDecimal value) {
        return String.format("$%,.2f", value);
    }
}