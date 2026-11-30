
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class Analytics extends JDialog {

    double balance = 0;
    double portfolioValue = 0;
    int buys = 0;
    int sells = 0;

    ArrayList<String> symbols = new ArrayList<>();
    ArrayList<Double> values = new ArrayList<>();

    Color dark = new Color(15, 23, 42);
    Color panel = new Color(30, 41, 59);
    Color green = new Color(74, 222, 128);
    Color blue = new Color(56, 189, 248);

    public Analytics(JFrame parent) {

        super(parent, "Trading Analytics", true);

        setSize(1100, 650);
        setLocationRelativeTo(parent);

        loadAnalytics();

        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(dark);
        main.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Trading Performance Analytics");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 28));

        main.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(15, 20));
        center.setBackground(dark);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setBackground(dark);

        double accountValue = balance + portfolioValue;
        double profit = accountValue - 100000;

        cards.add(createCard("Available Cash", balance, blue));
        cards.add(createCard("Portfolio Value", portfolioValue, blue));
        cards.add(createCard("Account Value", accountValue, green));
        cards.add(createCard("Overall Profit/Loss", profit,
            profit >= 0 ? green : Color.RED));

        center.add(cards, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 2, 15, 15));
        charts.setBackground(dark);

        charts.add(new BarChart());
        charts.add(new PieChart());

        center.add(charts, BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        add(main);
        setVisible(true);
    }

    private JPanel createCard(String name, double value, Color color) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBackground(panel);
        card.setBorder(
            BorderFactory.createEmptyBorder(15, 12, 15, 12));

        JLabel label = new JLabel(name);
        label.setForeground(Color.LIGHT_GRAY);

        JLabel amount = new JLabel(String.format("$%,.2f", value));
        amount.setForeground(color);
        amount.setFont(new Font("Arial", Font.BOLD, 21));

        card.add(label);
        card.add(amount);

        return card;
    }

    private void loadAnalytics() {

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(
                "SELECT balance FROM wallet WHERE id=1")) {

                if (rs.next()) {
                    balance = rs.getDouble("balance");
                }
            }

            try (ResultSet rs = stmt.executeQuery(
                "SELECT p.symbol, p.quantity*s.price AS value " +
                "FROM portfolio p JOIN stocks s " +
                "ON p.symbol=s.symbol")) {

                while (rs.next()) {

                    symbols.add(rs.getString("symbol"));
                    values.add(rs.getDouble("value"));

                    portfolioValue += rs.getDouble("value");
                }
            }

            try (ResultSet rs = stmt.executeQuery(
                "SELECT trade_type, COUNT(*) AS total " +
                "FROM transactions GROUP BY trade_type")) {

                while (rs.next()) {

                    if ("BUY".equals(rs.getString("trade_type"))) {
                        buys = rs.getInt("total");
                    } else if ("SELL".equals(rs.getString("trade_type"))) {
                        sells = rs.getInt("total");
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    class BarChart extends JPanel {

        BarChart() {
            setBackground(panel);
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            g2.drawString("Trading Activity", 25, 35);

            int max = Math.max(1, Math.max(buys, sells));
            int height = Math.max(1, getHeight() - 130);
            int base = getHeight() - 55;

            int buyHeight = (int)((double) buys / max * height);
            int sellHeight = (int)((double) sells / max * height);

            int x1 = getWidth() / 4;
            int x2 = getWidth() * 3 / 5;

            g2.setColor(green);
            g2.fillRoundRect(x1, base - buyHeight,
                70, buyHeight, 10, 10);

            g2.setColor(new Color(248, 113, 113));
            g2.fillRoundRect(x2, base - sellHeight,
                70, sellHeight, 10, 10);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 15));

            g2.drawString("BUY: " + buys, x1, base + 25);
            g2.drawString("SELL: " + sells, x2, base + 25);
        }
    }

    class PieChart extends JPanel {

        Color[] colors = {
            new Color(56, 189, 248),
            new Color(74, 222, 128),
            new Color(250, 204, 21),
            new Color(192, 132, 252),
            new Color(248, 113, 113)
        };

        PieChart() {
            setBackground(panel);
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            g2.drawString("Portfolio Allocation", 25, 35);

            if (portfolioValue <= 0) {
                g2.drawString("No stocks purchased yet", 25, 100);
                return;
            }

            int size = Math.min(
                getWidth() / 2, getHeight() - 100);

            int start = 0;

            for (int i = 0; i < values.size(); i++) {

                int angle = (i == values.size() - 1)
                    ? 360 - start
                    : (int)(values.get(i) / portfolioValue * 360);

                g2.setColor(colors[i % colors.length]);

                g2.fillArc(20, 65, size, size, start, angle);

                start += angle;

                int legendX = size + 40;
                int legendY = 80 + i * 30;

                g2.fillRect(legendX, legendY, 14, 14);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.PLAIN, 13));

                g2.drawString(symbols.get(i) + " " +
                    String.format("%.1f%%",
                        values.get(i) / portfolioValue * 100),
                    legendX + 20, legendY + 12);
            }

            g2.setColor(panel);
            g2.fillOval(20 + size / 4, 65 + size / 4,
                size / 2, size / 2);
        }
    }
}