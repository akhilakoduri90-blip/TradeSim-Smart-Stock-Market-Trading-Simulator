
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class SellStock extends JDialog {

    JComboBox<String> stockBox;
    JTextField quantityField;

    public SellStock(JFrame parent) {

        super(parent, "Sell Stocks", true);

        setSize(450, 250);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(3, 2, 10, 15));

        stockBox = new JComboBox<>();
        quantityField = new JTextField();

        add(new JLabel("Select Stock:"));
        add(stockBox);

        add(new JLabel("Quantity:"));
        add(quantityField);

        JButton sellButton = new JButton("Confirm Sale");
        sellButton.setBackground(new Color(220, 38, 38));
        sellButton.setForeground(Color.WHITE);

        JButton cancelButton = new JButton("Cancel");

        add(sellButton);
        add(cancelButton);

        loadStocks();

        sellButton.addActionListener(e -> sellStock());
        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void loadStocks() {

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT symbol FROM portfolio WHERE quantity > 0")) {

            while (rs.next()) {
                stockBox.addItem(rs.getString("symbol"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void sellStock() {

        try {

            String symbol = (String) stockBox.getSelectedItem();
            int quantity = Integer.parseInt(
                quantityField.getText().trim());

            if (symbol == null || quantity <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Select a stock and enter a valid quantity.");
                return;
            }

            try (Connection con = DatabaseConnection.getConnection()) {

                con.setAutoCommit(false);

                try {

                    try (PreparedStatement ps = con.prepareStatement(
                        "SELECT balance FROM wallet WHERE id=1 FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Wallet not found");
                        }
                    }

                    int available;
                    BigDecimal price;

                    try (PreparedStatement ps = con.prepareStatement(
                        "SELECT p.quantity, s.price FROM portfolio p " +
                        "JOIN stocks s ON p.symbol=s.symbol " +
                        "WHERE p.symbol=? FOR UPDATE")) {

                        ps.setString(1, symbol);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException("Stock not found");
                            }

                            available = rs.getInt("quantity");
                            price = rs.getBigDecimal("price");
                        }
                    }

                    if (quantity > available) {
                        con.rollback();

                        JOptionPane.showMessageDialog(this,
                            "Insufficient shares!");
                        return;
                    }

                    BigDecimal total = price.multiply(
                        BigDecimal.valueOf(quantity));

                    try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE portfolio SET quantity=quantity-? " +
                        "WHERE symbol=?")) {

                        ps.setInt(1, quantity);
                        ps.setString(2, symbol);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM portfolio WHERE symbol=? AND quantity=0")) {

                        ps.setString(1, symbol);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE wallet SET balance=balance+? WHERE id=1")) {

                        ps.setBigDecimal(1, total);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO transactions " +
                        "(symbol, trade_type, quantity, price, total_amount) " +
                        "VALUES (?, 'SELL', ?, ?, ?)")) {

                        ps.setString(1, symbol);
                        ps.setInt(2, quantity);
                        ps.setBigDecimal(3, price);
                        ps.setBigDecimal(4, total);
                        ps.executeUpdate();
                    }

                    con.commit();

                    JOptionPane.showMessageDialog(this,
                        "Stock sold successfully!\nAmount: $" + total);

                    dispose();

                } catch (Exception e) {
                    con.rollback();
                    throw e;
                }
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                "Enter a valid quantity.");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}