
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class BuyStock extends JDialog {

    JComboBox<String> stockBox;
    JTextField quantityField;

    public BuyStock(JFrame parent) {

        super(parent, "Buy Stocks", true);

        setSize(450, 280);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4, 2, 10, 15));

        stockBox = new JComboBox<>();
        quantityField = new JTextField();

        add(new JLabel("Select Stock:"));
        add(stockBox);

        add(new JLabel("Quantity:"));
        add(quantityField);

        JButton buyButton = new JButton("Confirm Purchase");
        buyButton.setBackground(new Color(22, 163, 74));
        buyButton.setForeground(Color.WHITE);

        JButton cancelButton = new JButton("Cancel");

        add(buyButton);
        add(cancelButton);

        loadStocks();

        buyButton.addActionListener(e -> buyStock());
        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void loadStocks() {

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT symbol FROM stocks")) {

            while (rs.next()) {
                stockBox.addItem(rs.getString("symbol"));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void buyStock() {

        try {

            String symbol = (String) stockBox.getSelectedItem();
            int quantity = Integer.parseInt(quantityField.getText().trim());

            if (quantity <= 0 || symbol == null) {
                JOptionPane.showMessageDialog(this,
                    "Select a stock and enter a valid quantity.");
                return;
            }

            try (Connection con = DatabaseConnection.getConnection()) {

                con.setAutoCommit(false);

                try {

                    BigDecimal balance;
                    BigDecimal price;

                    try (PreparedStatement ps = con.prepareStatement(
                        "SELECT balance FROM wallet WHERE id=1 FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Wallet not found");
                        }

                        balance = rs.getBigDecimal("balance");
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                        "SELECT price FROM stocks WHERE symbol=?")) {

                        ps.setString(1, symbol);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Stock not found");
                            }

                            price = rs.getBigDecimal("price");
                        }
                    }

                    BigDecimal total = price.multiply(
                        BigDecimal.valueOf(quantity));

                    if (balance.compareTo(total) < 0) {
                        con.rollback();
                        JOptionPane.showMessageDialog(this,
                            "Insufficient virtual balance!");
                        return;
                    }

                    int oldQuantity = 0;
                    BigDecimal oldPrice = BigDecimal.ZERO;

                    try (PreparedStatement ps = con.prepareStatement(
                        "SELECT quantity, avg_price FROM portfolio WHERE symbol=?")) {

                        ps.setString(1, symbol);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                oldQuantity = rs.getInt("quantity");
                                oldPrice = rs.getBigDecimal("avg_price");
                            }
                        }
                    }

                    int newQuantity = Math.addExact(oldQuantity, quantity);

                    BigDecimal average = oldPrice.multiply(
                        BigDecimal.valueOf(oldQuantity))
                        .add(total)
                        .divide(BigDecimal.valueOf(newQuantity),
                            2, RoundingMode.HALF_UP);

                    try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO portfolio(symbol, quantity, avg_price) " +
                        "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE " +
                        "quantity=?, avg_price=?")) {

                        ps.setString(1, symbol);
                        ps.setInt(2, newQuantity);
                        ps.setBigDecimal(3, average);
                        ps.setInt(4, newQuantity);
                        ps.setBigDecimal(5, average);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE wallet SET balance=balance-? WHERE id=1")) {

                        ps.setBigDecimal(1, total);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO transactions " +
                        "(symbol, trade_type, quantity, price, total_amount) " +
                        "VALUES (?, 'BUY', ?, ?, ?)")) {

                        ps.setString(1, symbol);
                        ps.setInt(2, quantity);
                        ps.setBigDecimal(3, price);
                        ps.setBigDecimal(4, total);
                        ps.executeUpdate();
                    }

                    con.commit();

                    JOptionPane.showMessageDialog(this,
                        "Stock purchased successfully!\nTotal: $" + total);

                    dispose();

                } catch (Exception e) {
                    con.rollback();
                    throw e;
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid quantity.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
