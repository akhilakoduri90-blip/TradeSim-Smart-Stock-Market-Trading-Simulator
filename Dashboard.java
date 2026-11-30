
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Dashboard extends JFrame {

    Color dark = new Color(15, 23, 42);
    Color panel = new Color(30, 41, 59);
    Color accent = new Color(56, 189, 248);

    JLabel balanceLabel;
    DefaultTableModel model;

    public Dashboard() {

        setTitle("TradeSim - Smart Stock Market Trading Simulator");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(dark);
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setLayout(new GridLayout(10, 1, 5, 10));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel logo = new JLabel("TradeSim");
        logo.setForeground(accent);
        logo.setFont(new Font("Arial", Font.BOLD, 30));
        sidebar.add(logo);

        String[] menus = {
            "Dashboard",
            "Buy Stocks",
            "Sell Stocks",
            "My Portfolio",
            "Transaction History",
            "Analytics",
            "Simulate Market",
            "Reports",
            "Refresh Data"
        };

        for (String menu : menus) {

            JButton button = new JButton(menu);
            button.setBackground(panel);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setFont(new Font("Arial", Font.BOLD, 14));

            sidebar.add(button);

            button.addActionListener(e -> {

                switch (menu) {

                    case "Dashboard":
                    case "Refresh Data":
                        loadData();
                        break;

                    case "Buy Stocks":
                        new BuyStock(this);
                        loadData();
                        break;

                    case "Sell Stocks":
                        new SellStock(this);
                        loadData();
                        break;

                    case "My Portfolio":
                        new Portfolio(this);
                        break;

                    case "Transaction History":
                        new TransactionHistory(this);
                        break;

                    case "Analytics":
                        new Analytics(this);
                        break;

                    case "Simulate Market":
                        MarketSimulation.simulate(this);
                        loadData();
                        break;

                    case "Reports":
                        Reports.export(this);
                        break;
                }
            });
        }

        add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(
            new BorderLayout(20, 20));

        content.setBackground(dark);
        content.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JPanel header = new JPanel(
            new GridLayout(3, 1, 5, 10));

        header.setBackground(dark);

        JLabel title = new JLabel("Trading Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Virtual Stock Trading | Market Overview");

        subtitle.setForeground(Color.LIGHT_GRAY);

        balanceLabel = new JLabel("Virtual Balance: $0.00");
        balanceLabel.setFont(
            new Font("Arial", Font.BOLD, 26));

        balanceLabel.setForeground(
            new Color(74, 222, 128));

        header.add(title);
        header.add(subtitle);
        header.add(balanceLabel);

        content.add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{
                "Symbol", "Company", "Market Price"
            }, 0) {

            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setBackground(panel);
        table.setForeground(Color.WHITE);
        table.setRowHeight(45);
        table.setFont(new Font("Arial", Font.PLAIN, 16));

        table.getTableHeader().setBackground(dark);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(panel);

        content.add(scroll, BorderLayout.CENTER);

        JLabel footer = new JLabel(
            "TradeSim | Virtual Trading | Simulated Market Prices");

        footer.setForeground(Color.GRAY);
        content.add(footer, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        loadData();
        setVisible(true);
    }

    private void loadData() {

        model.setRowCount(0);

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(
                "SELECT balance FROM wallet WHERE id=1")) {

                if (rs.next()) {

                    balanceLabel.setText(String.format(
                        "Virtual Balance: $%,.2f",
                        rs.getBigDecimal("balance")));
                }
            }

            try (ResultSet rs = stmt.executeQuery(
                "SELECT * FROM stocks ORDER BY symbol")) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getString("symbol"),
                        rs.getString("company_name"),
                        String.format("$%.2f",
                            rs.getBigDecimal("price"))
                    });
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Dashboard::new);
    }
}
